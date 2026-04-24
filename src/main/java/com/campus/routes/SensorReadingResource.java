package com.campus.routes;

import com.campus.exceptions.SensorUnavailableException;
import com.campus.model.Sensor;
import com.campus.model.SensorReading;
import com.campus.store.ReadingStore;
import com.campus.store.SensorStore;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SensorReadingResource {

    private final String sensorId;
    private final UriInfo uriInfo;

    public SensorReadingResource(String sensorId, UriInfo uriInfo) {
        this.sensorId = sensorId;
        this.uriInfo = uriInfo;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<SensorReading> getReadings() {
        Sensor sensor = SensorStore.getById(sensorId);

        if (sensor == null) {
            throw new WebApplicationException(Response.status(Response.Status.NOT_FOUND)
                    .entity(errorBody(Response.Status.NOT_FOUND, "Sensor not found."))
                    .type(MediaType.APPLICATION_JSON)
                    .build());
        }

        return ReadingStore.getBySensorId(sensorId);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor sensor = SensorStore.getById(sensorId);

        if (sensor == null) {
            return error(Response.Status.NOT_FOUND, "Sensor not found.");
        }

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())
                || "OFFLINE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor is currently unavailable for new readings.");
        }

        if (reading == null) {
            return error(Response.Status.BAD_REQUEST, "Reading body is required.");
        }

        reading.setId(UUID.randomUUID().toString());
        reading.setTimestamp(System.currentTimeMillis());

        ReadingStore.addReading(sensorId, reading);

        URI location = uriInfo.getAbsolutePathBuilder().path(reading.getId()).build();

        return Response.created(location)
                .entity(reading)
                .build();
    }

    private Response error(Response.Status status, String message) {
        return Response.status(status)
                .entity(errorBody(status, message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private Map<String, Object> errorBody(Response.Status status, String message) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("status", status.getStatusCode());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return body;
    }
}