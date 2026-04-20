package uk.ac.westminster.smartcampus.store;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import uk.ac.westminster.smartcampus.model.Room;
import uk.ac.westminster.smartcampus.model.Sensor;
import uk.ac.westminster.smartcampus.model.SensorReading;

/** In-memory singleton data for the demo API (thread-safe maps). */
public final class CampusStore {

    private static final Map<String, Room> ROOMS = new ConcurrentHashMap<>();
    private static final Map<String, Sensor> SENSORS = new ConcurrentHashMap<>();
    private static final Map<String, List<SensorReading>> SENSOR_READINGS = new ConcurrentHashMap<>();

    private CampusStore() {
        // Utility class
    }

    public static Map<String, Room> rooms() {
        return ROOMS;
    }

    public static Map<String, Sensor> sensors() {
        return SENSORS;
    }

    public static Map<String, List<SensorReading>> sensorReadings() {
        return SENSOR_READINGS;
    }

    public static List<SensorReading> readingsFor(String sensorId) {
        // Creates the per-sensor list on first access
        return SENSOR_READINGS.computeIfAbsent(sensorId, key -> new CopyOnWriteArrayList<>());
    }
}
