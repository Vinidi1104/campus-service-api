package com.campus.routes;

import com.campus.exceptions.LinkedResourceNotFoundException;
import com.campus.model.Room;
import com.campus.model.Sensor;
import com.campus.store.RoomStore;
import com.campus.store.SensorStore;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/sensors")
public class SensorResource {

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Collection<Sensor> getAllSensors(@QueryParam("type") String type) {
        if (type != null && !type.trim().isEmpty()) {
            return SensorStore.getByType(type);
        }
        return SensorStore.getAll();
    }

    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = SensorStore.getById(sensorId);

        if (sensor == null) {
            return error(Response.Status.NOT_FOUND, "Sensor not found.");
        }

        return Response.ok(sensor).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addSensor(Sensor sensor) {
        if (sensor == null) {
            return error(Response.Status.BAD_REQUEST, "Sensor body is required.");
        }

        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            return error(Response.Status.BAD_REQUEST, "Sensor id is required.");
        }

        if (sensor.getType() == null || sensor.getType().trim().isEmpty()) {
            return error(Response.Status.BAD_REQUEST, "Sensor type is required.");
        }

        if (sensor.getStatus() == null || sensor.getStatus().trim().isEmpty()) {
            return error(Response.Status.BAD_REQUEST, "Sensor status is required.");
        }

        String status = sensor.getStatus().trim().toUpperCase();
        if (!status.equals("ACTIVE") && !status.equals("MAINTENANCE") && !status.equals("OFFLINE")) {
            return error(Response.Status.BAD_REQUEST,
                    "Sensor status must be ACTIVE, MAINTENANCE, or OFFLINE.");
        }
        sensor.setStatus(status);

        if (sensor.getRoomId() == null || sensor.getRoomId().trim().isEmpty()) {
            return error(Response.Status.BAD_REQUEST, "Room id is required.");
        }

        Room room = RoomStore.getById(sensor.getRoomId());

        if (room == null) {
            throw new LinkedResourceNotFoundException("Referenced room does not exist.");
        }

        boolean added = SensorStore.add(sensor);

        if (!added) {
            return error(Response.Status.CONFLICT, "Sensor already exists.");
        }

        List<String> sensorIds = room.getSensorIds();
        if (sensorIds != null && !sensorIds.contains(sensor.getId())) {
            sensorIds.add(sensor.getId());
        }

        URI location = uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build();

        return Response.created(location)
                .entity(sensor)
                .build();
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        Sensor sensor = SensorStore.getById(sensorId);

        if (sensor == null) {
            throw new WebApplicationException(
                    Response.status(Response.Status.NOT_FOUND)
                            .entity(errorBody(Response.Status.NOT_FOUND, "Sensor not found."))
                            .type(MediaType.APPLICATION_JSON)
                            .build()
            );
        }

        return new SensorReadingResource(sensorId, uriInfo);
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