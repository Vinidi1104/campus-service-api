package com.campus.store;

import com.campus.model.Sensor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SensorStore {

    private static final Map<String, Sensor> sensors = new HashMap<String, Sensor>();

    static {
        sensors.put("TEMP-001", new Sensor("TEMP-001", "Temperature", "ACTIVE", 24.5, "LIB-301"));
        sensors.put("CO2-001", new Sensor("CO2-001", "CO2", "ACTIVE", 420.0, "LIB-301"));
        sensors.put("OCC-101", new Sensor("OCC-101", "Occupancy", "MAINTENANCE", 0.0, "ENG-201"));
    }

    public static synchronized Collection<Sensor> getAll() {
        return new ArrayList<>(sensors.values());
    }

    public static synchronized Sensor getById(String id) {
        return sensors.get(id);
    }

    public static synchronized boolean add(Sensor sensor) {
        if (sensors.containsKey(sensor.getId())) {
            return false;
        }

        sensors.put(sensor.getId(), sensor);
        return true;
    }

    public static synchronized List<Sensor> getByType(String type) {
        List<Sensor> result = new ArrayList<Sensor>();

        for (Sensor sensor : sensors.values()) {
            if (sensor.getType() != null && sensor.getType().equalsIgnoreCase(type)) {
                result.add(sensor);
            }
        }

        return result;
    }
}