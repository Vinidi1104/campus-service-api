package com.campus.routes;

import com.campus.exceptions.RoomNotEmptyException;
import com.campus.model.Room;
import com.campus.store.RoomStore;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Path("/rooms")
public class RoomResource {

    @Context
    private UriInfo uriInfo;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Collection<Room> getAllRooms() {
        return RoomStore.getAll();
    }

    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = RoomStore.getById(roomId);

        if (room == null) {
            return error(Response.Status.NOT_FOUND, "Room not found.");
        }

        return Response.ok(room).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addRoom(Room room) {
        if (room == null) {
            return error(Response.Status.BAD_REQUEST, "Room body is required.");
        }

        if (room.getId() == null || room.getId().trim().isEmpty()) {
            return error(Response.Status.BAD_REQUEST, "Room id is required.");
        }

        if (room.getName() == null || room.getName().trim().isEmpty()) {
            return error(Response.Status.BAD_REQUEST, "Room name is required.");
        }

        if (room.getCapacity() <= 0) {
            return error(Response.Status.BAD_REQUEST, "Room capacity must be greater than 0.");
        }

        if (room.getSensorIds() == null) {
            room.setSensorIds(new java.util.ArrayList<String>());
        }

        boolean added = RoomStore.add(room);

        if (!added) {
            return error(Response.Status.CONFLICT, "Room already exists.");
        }

        URI location = uriInfo.getAbsolutePathBuilder().path(room.getId()).build();

        return Response.created(location)
                .entity(room)
                .build();
    }

    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = RoomStore.getById(roomId);

        if (room == null) {
            return error(Response.Status.NOT_FOUND, "Room not found.");
        }

        if (room.getSensorIds() != null && !room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room cannot be deleted because sensors are still assigned.");
        }

        RoomStore.delete(roomId);
        return Response.noContent().build();
    }

    private Response error(Response.Status status, String message) {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("status", status.getStatusCode());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);

        return Response.status(status)
                .entity(body)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}