/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.westminster.smartcampus.exceptions;

/**
 *
 * @author mikhail
 */
public class Exceptions {

    public static class RoomNotEmptyException extends RuntimeException {
        public RoomNotEmptyException(String roomId, int sensorCount) {
            super("Cannot delete room '" + roomId + "'. It still has " + sensorCount + " sensor(s) assigned.");
        }
    }

    public static class LinkedResourceNotFoundException extends RuntimeException {
        public LinkedResourceNotFoundException(String roomId) {
            super("The roomId '" + roomId + "' does not exist. Please link the sensor to a valid room.");
        }
    }

    public static class SensorUnavailableException extends RuntimeException {
        public SensorUnavailableException(String sensorId) {
            super("Sensor '" + sensorId + "' is currently under MAINTENANCE and cannot accept new readings.");
        }
    }
}
