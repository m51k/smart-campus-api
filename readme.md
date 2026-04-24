# Smart Campus Sensor & Room Management API

A RESTful API built with JAX-RS and Apache Tomcat for managing campus rooms and IoT sensors as part of the 5COSC022W Client-Server Architectures coursework.

---

## API Overview

- **Rooms**: Physical rooms on campus with capacity and sensor tracking
- **Sensors**: IoT devices deployed within rooms (Temperature, CO2, Occupancy, etc)
- **Sensor Readings**: Historical measurement data recorded by each sensor

---

## How to Build and Run

### Prerequisites
- Java 8 or higher
- Apache Maven
- Apache Tomcat 9
- NetBeans IDE

### Steps

**1. Clone the repository:**
```bash
git clone https://github.com/m51k/smart-campus-api.git
```

**2. Build the project:**
```bash
mvn clean package
```

**3. Deploy to Tomcat:**

Copy the generated WAR file to your Tomcat webapps folder:
```bash
cp target/smartcampus.war /path/to/tomcat/webapps/
```

Or in NetBeans: Right-click project and click **Run**

**4. Access the API:**
```
http://localhost:8080/smartcampus/api/v1/
```

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/` | Discovery endpoint |
| GET | `/api/v1/rooms` | Get all rooms |
| POST | `/api/v1/rooms` | Create a room |
| GET | `/api/v1/rooms/{roomId}` | Get a room by ID |
| DELETE | `/api/v1/rooms/{roomId}` | Delete a room |
| GET | `/api/v1/sensors` | Get all sensors |
| GET | `/api/v1/sensors?type={type}` | Filter sensors by type |
| POST | `/api/v1/sensors` | Create a sensor |
| GET | `/api/v1/sensors/{sensorId}/readings` | Get all readings for a sensor |
| POST | `/api/v1/sensors/{sensorId}/readings` | Add a reading for a sensor |

---

## Sample curl Commands

**1. Discovery endpoint:**
```bash
curl -X GET http://localhost:8080/smartcampus/api/v1/
```

**2. Create a room:**
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id": "LIB-301", "name": "Library Quiet Study", "capacity": 40}'
```

**3. Create a sensor linked to a room:**
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id": "TEMP-001", "type": "Temperature", "status": "ACTIVE", "roomId": "LIB-301"}'
```

**4. Add a reading to a sensor:**
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 23.5}'
```

**5. Filter sensors by type:**
```bash
curl -X GET http://localhost:8080/smartcampus/api/v1/sensors?type=Temperature
```

**6. Attempt to delete a room with sensors (expect 409):**
```bash
curl -X DELETE http://localhost:8080/smartcampus/api/v1/rooms/LIB-301
```

**7. Attempt to create a sensor with an invalid roomId (expect 422):**
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id": "CO2-999", "type": "CO2", "status": "ACTIVE", "roomId": "FAKE-999"}'
```

---

## Report - Question Answers

### Part 1 - Service Architecture & Setup

**Q1:**
By default, JAX-RS creates a brand new instance of a resource class for every single incoming HTTP request, meaning any data stored in an variables like a Map or List will get wiped out when the request finishes, so for data to survive between requests, you must store it somewhere shared, like a static field, a separate singleton service class, such as the DataStore.java class in this project, or a database.

**Q2:**
Without HATEOAS, developers must hardcode URLs and rely on static documentation that becomes outdated the moment the API changes, so any update to endpoints or workflow breaks the client and forces a rewrite. With HATEOAS, the server includes links in every response that show the client exactly what it can do next and where to go, meaning the client discovers the API dynamically from a single entry point and stays stable even as the backend evolves. In this project, the discovery endpoint at GET /api/v1/ demonstrates this by returning links to all primary resource collections, such as /api/v1/rooms and /api/v1/sensors, meaning a client only ever needs to know one URL to navigate the entire API. If the rooms path were changed to /api/v1/campus-rooms in the future, only the server's discovery response would need updating any client following the links rather than hardcoding the path would continue to work without any changes on its side.

---

### Part 2 - Room Management

**Q3:**
Returning only IDs keeps responses small and uses less network bandwidth, but forces the client to make a follow-up GET request for every single room it wants details on, which increases complexity and latency. Returning full room objects gives the client everything it needs in a single response, which is simpler to work with but uses more bandwidth as the list grows. In this project, the GET /api/v1/rooms endpoint returns full room objects including the room ID, name, capacity and assigned sensor IDs. This is the better choice for a campus system since the number of rooms is relatively small and clients such as a facilities management dashboard will almost always need the full details immediately rather than just the IDs.

**Q4:**
DELETE is idempotent in a proper REST implementation. The first DELETE request removes the room and returns a 204 No Content or 200 OK. If the client accidentally sends the exact same DELETE again, the room no longer exists, so the server simply returns a 404 Not Found. The system state remains the same after the first deletion, and no error or corruption occurs. The client can safely retry without worrying about duplicate side effects.

---

### Part 3 - Sensor Operations & Linking

**Q5:**
If a client sends data as text/plain or application/xml but the POST method is annotated with @Consumes(MediaType.APPLICATION_JSON), the JAX-RS runtime checks the Content-Type header before the request ever reaches the method. Since the format does not match what the method accepts, the server returns a 415 Unsupported Media Type error. The method body never executes, and the client must resend the request with the correct application/json format.

**Q6:**
Using query parameters for filtering keeps the URL structure clean because the base path still represents the collection itself, while filters are optional modifiers added to the end. If the filter were part of the path, every possible combination of filters would need its own distinct URL pattern, which quickly becomes rigid and hard to maintain. Query parameters also allow multiple filters to be combined easily, such as filtering by type and status at the same time, without requiring a completely new endpoint. This approach follows REST conventions where the path identifies the resource and the query string handles search and refinement.

---

### Part 4 - Deep Nesting with Sub-Resources

**Q7:**
The Sub-Resource Locator pattern splits nested endpoints into separate classes instead of putting every possible path into one controller. In a large API, putting sensors, readings, alerts, and users all in one file will result in code that is hard to read, test, and maintain. With sub-resource locators, a root resource like SensorResource handles /sensors/{id} and then delegates deeper paths such as /readings or /alerts to their own dedicated classes. Each class owns a single domain, so developers can work on different parts of the API without touching the same file. This separation also makes unit testing easier because each locator can be tested in isolation. As the API grows, new nested resources can be added by creating new classes rather than bloating an existing one.

---

### Part 5 - Advanced Error Handling, Exception Mapping & Logging

**Q8:**
A 404 means the URL itself was not found, so if the client posts valid JSON to a correct endpoint but includes a reference to a nonexistent building ID inside that JSON, returning 404 would misleadingly suggest the endpoint is wrong. A 422 signals that the server understood the request, the JSON syntax is fine, and the URL exists, but the content contains a semantic error such as a broken reference that prevents processing. This gives the client a much clearer picture of what actually went wrong.

**Q9:**
Exposing stack traces reveals your internal class names, package structure, and framework versions to anyone who hits an error. An attacker can use this to identify known vulnerabilities in those libraries and plan targeted attacks. Stack traces may also leak file paths or database details. The safe practice is to return a generic error message to the client and keep the full trace in your internal logs only.

**Q10:**
Manually adding logging to every resource method duplicates the same code across dozens of endpoints, which makes the business logic harder to read and easy to forget when adding new methods. A JAX-RS filter centralizes logging in one place, so every request is captured automatically without touching the resource classes at all. This keeps the business logic clean, makes updates trivial since you change one file instead of many, and guarantees consistent behavior across the entire API.
