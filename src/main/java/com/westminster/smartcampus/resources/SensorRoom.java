/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.westminster.smartcampus.resources;

import com.westminster.smartcampus.exceptions.Exceptions;
import com.westminster.smartcampus.models.Room;
import com.westminster.smartcampus.store.DataStore;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 *
 * @author mikhail
 */
@Path("/rooms")
public class SensorRoom {
    DataStore store = DataStore.getInstance();
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllRooms() {
        List<Room> roomList = new ArrayList<>(store.getRooms().values());
        return Response.ok(roomList).build();
    }
 
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        if (store.getRooms().containsKey(room.getId())) {
            return Response.status(409)
                    .entity("{\"error\": \"A room with this ID already exists.\"}")
                    .build();
        }
 
        store.getRooms().put(room.getId(), room);
        return Response.status(201).entity(room).build();
    }
 
    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);
 
        if (room == null) {
            return Response.status(404)
                    .entity("{\"error\": \"Room not found with ID: " + roomId + "\"}")
                    .build();
        }
 
        return Response.ok(room).build();
    }
 
    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = store.getRooms().get(roomId);
 
        if (room == null) {
            return Response.status(404)
                    .entity("{\"error\": \"Room not found with ID: " + roomId + "\"}")
                    .build();
        }
 
        if (!room.getSensorIds().isEmpty()) {
            throw new Exceptions.RoomNotEmptyException(roomId, room.getSensorIds().size());
        }
 
        store.getRooms().remove(roomId);
        return Response.noContent().build();
    }
}
