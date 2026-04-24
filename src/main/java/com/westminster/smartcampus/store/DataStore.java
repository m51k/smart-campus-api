/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.westminster.smartcampus.store;

import com.westminster.smartcampus.models.Room;
import com.westminster.smartcampus.models.Sensor;
import com.westminster.smartcampus.models.SensorReading;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 *
 * @author mikhail
 */
public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    public static DataStore getInstance() {
        return INSTANCE;
    }
    

    private final HashMap<String, Room> rooms = new HashMap<>();
    private final HashMap<String, Sensor> sensors = new HashMap<>();
    private final HashMap<String, List<SensorReading>> readings = new HashMap<>();

    public HashMap<String, Room> getRooms() { return rooms; }
    public HashMap<String, Sensor> getSensors() { return sensors; }

    public List<SensorReading> getReadingsForSensor(String sensorId) {
        readings.putIfAbsent(sensorId, new ArrayList<>());
        return readings.get(sensorId);
    }
}

