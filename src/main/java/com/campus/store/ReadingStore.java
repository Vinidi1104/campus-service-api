package com.campus.store;

import com.campus.model.Sensor;
import com.campus.model.SensorReading;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReadingStore {

    private static final Map<String, List<SensorReading>> readings = new HashMap<String, List<SensorReading>>();

    static {
        ArrayList<SensorReading> tempReadings = new ArrayList<SensorReading>();
        tempReadings.add(new SensorReading("R1", System.currentTimeMillis(), 24.5));
        readings.put("TEMP-001", tempReadings);

        ArrayList<SensorReading> co2Readings = new ArrayList<SensorReading>();
        co2Readings.add(new SensorReading("R2", System.currentTimeMillis(), 420.0));
        readings.put("CO2-001", co2Readings);
    }

    public static synchronized List<SensorReading> getBySensorId(String sensorId) {
        List<SensorReading> list = readings.get(sensorId);

        if (list == null) {
            return new ArrayList<SensorReading>();
        }

        return new ArrayList<>(list);
    }

    public static synchronized void addReading(String sensorId, SensorReading reading) {
        List<SensorReading> list = readings.get(sensorId);

        if (list == null) {
            list = new ArrayList<SensorReading>();
            readings.put(sensorId, list);
        }

        list.add(reading);

        Sensor sensor = SensorStore.getById(sensorId);
        if (sensor != null) {
            sensor.setCurrentValue(reading.getValue());
        }
    }
}