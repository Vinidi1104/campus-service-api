package com.campus.api;

import com.campus.exceptions.GlobalExceptionMapper;
import com.campus.exceptions.LinkedResourceNotFoundExceptionMapper;
import com.campus.exceptions.LoggingFilter;
import com.campus.exceptions.RoomNotEmptyExceptionMapper;
import com.campus.exceptions.SensorUnavailableExceptionMapper;
import com.campus.routes.RootResource;
import com.campus.routes.RoomResource;
import com.campus.routes.SensorResource;

import org.glassfish.jersey.server.ResourceConfig;

import javax.ws.rs.ApplicationPath;

@ApplicationPath("/api/v1")
public class CampusApplication extends ResourceConfig {

    public CampusApplication() {
        register(RootResource.class);
        register(RoomResource.class);
        register(SensorResource.class);

        register(RoomNotEmptyExceptionMapper.class);
        register(LinkedResourceNotFoundExceptionMapper.class);
        register(SensorUnavailableExceptionMapper.class);
        register(GlobalExceptionMapper.class);
        register(LoggingFilter.class);
    }
}
