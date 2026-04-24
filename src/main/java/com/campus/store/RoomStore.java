package com.campus.store;

import com.campus.model.Room;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class RoomStore {

    private static final Map<String, Room> rooms = new HashMap<String, Room>();

    static {
        ArrayList<String> room1Sensors = new ArrayList<String>();
        room1Sensors.add("TEMP-001");
        room1Sensors.add("CO2-001");

        ArrayList<String> room2Sensors = new ArrayList<String>();
        room2Sensors.add("OCC-101");

        rooms.put("LIB-301", new Room("LIB-301", "Library Quiet Study", 120, room1Sensors));
        rooms.put("ENG-201", new Room("ENG-201", "Engineering Lab", 60, room2Sensors));
        rooms.put("HALL-1", new Room("HALL-1", "Main Lecture Hall", 300, new ArrayList<String>()));
    }

    public static synchronized Collection<Room> getAll() {
        return new ArrayList<>(rooms.values());
    }

    public static synchronized Room getById(String id) {
        return rooms.get(id);
    }

    public static synchronized boolean add(Room room) {
        if (rooms.containsKey(room.getId())) {
            return false;
        }

        rooms.put(room.getId(), room);
        return true;
    }

    public static synchronized boolean delete(String id) {
        return rooms.remove(id) != null;
    }
}