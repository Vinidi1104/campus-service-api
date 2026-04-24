package com.campus.routes;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/")
public class RootResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> home() {
        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, String> contact = new LinkedHashMap<>();
        Map<String, String> links = new LinkedHashMap<>();

        contact.put("email", "admin@campus.local");
        contact.put("role", "API Administrator");

        links.put("self", "/api/v1/");
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        links.put("sensorReadings", "/api/v1/sensors/{sensorId}/readings");

        data.put("name", "Smart Campus API");
        data.put("version", "v1");
        data.put("status", "running");
        data.put("contact", contact);
        data.put("links", links);

        return data;
    }
}