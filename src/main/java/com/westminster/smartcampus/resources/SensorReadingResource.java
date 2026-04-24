/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.westminster.smartcampus.resources;

import com.westminster.smartcampus.exceptions.Exceptions;
import com.westminster.smartcampus.models.Sensor;
import com.westminster.smartcampus.models.SensorReading;
import com.westminster.smartcampus.store.DataStore;
import java.util.List;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 *
 * @author mikhail
 */
public class SensorReadingResource {
 
    private final String sensorId;
    DataStore store = DataStore.getInstance();
 
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }
 
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadings() {
        // Check sensor exists
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            return Response.status(404)
                    .entity("{\"error\": \"Sensor not found with ID: " + sensorId + "\"}")
                    .build();
        }
 
        List<SensorReading> readings = store.getReadingsForSensor(sensorId);
        return Response.ok(readings).build();
    }
 
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor sensor = store.getSensors().get(sensorId);
        if (sensor == null) {
            return Response.status(404)
                    .entity("{\"error\": \"Sensor not found with ID: " + sensorId + "\"}")
                    .build();
        }
 
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new Exceptions.SensorUnavailableException(sensorId);
        }
 
        reading.setId(UUID.randomUUID().toString());
        reading.setTimestamp(System.currentTimeMillis());
 
        store.getReadingsForSensor(sensorId).add(reading);
        sensor.setCurrentValue(reading.getValue());
 
        return Response.status(201).entity(reading).build();
    }
}