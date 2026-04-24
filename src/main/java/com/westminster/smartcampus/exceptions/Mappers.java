/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.westminster.smartcampus.exceptions;

import com.westminster.smartcampus.exceptions.Exceptions.*;
import com.westminster.smartcampus.models.ErrorMessage;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 *
 * @author mikhail
 */
public class Mappers {

    @Provider
    public static class RoomNotEmptyMapper implements ExceptionMapper<RoomNotEmptyException> {
        @Override
        public Response toResponse(RoomNotEmptyException e) {
            ErrorMessage error = new ErrorMessage(
                e.getMessage(),
                409,
                "https://smartcampus.westminster.ac.uk/api/docs/errors"
            );
            return Response.status(409)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(error)
                    .build();
        }
    }

    @Provider
    public static class LinkedResourceNotFoundMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
        @Override
        public Response toResponse(LinkedResourceNotFoundException e) {
            ErrorMessage error = new ErrorMessage(
                e.getMessage(),
                422,
                "https://smartcampus.westminster.ac.uk/api/docs/errors"
            );
            return Response.status(422)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(error)
                    .build();
        }
    }

    @Provider
    public static class SensorUnavailableMapper implements ExceptionMapper<SensorUnavailableException> {
        @Override
        public Response toResponse(SensorUnavailableException e) {
            ErrorMessage error = new ErrorMessage(
                e.getMessage(),
                403,
                "https://smartcampus.westminster.ac.uk/api/docs/errors"
            );
            return Response.status(403)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(error)
                    .build();
        }
    }

    @Provider
    public static class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
        private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());
        @Override
        public Response toResponse(Throwable e) {
            LOGGER.log(Level.SEVERE, "Unexpected error: " + e.getMessage(), e);
            ErrorMessage error = new ErrorMessage(
                "An unexpected internal server error occurred. Please contact the administrator.",
                500,
                "https://smartcampus.westminster.ac.uk/api/docs/errors"
            );
            return Response.status(500)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(error)
                    .build();
        }
    }
}
