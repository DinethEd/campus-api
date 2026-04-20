package uk.ac.westminster.smartcampus.api.resource;

import java.util.List;
import java.util.UUID;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import uk.ac.westminster.smartcampus.api.exception.SensorUnavailableException;
import uk.ac.westminster.smartcampus.model.Sensor;
import uk.ac.westminster.smartcampus.model.SensorReading;
import uk.ac.westminster.smartcampus.store.CampusStore;

/** Readings for one sensor: GET list, POST new reading (under /sensors/{id}/readings). */
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorReadingResource {

    private final String sensorId; // Parent sensor from sub-resource locator

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    @GET
    public List<SensorReading> getAllReadings() {
        ensureSensorExists();
        return CampusStore.readingsFor(sensorId);
    }

    @POST
    public Response addReading(SensorReading reading) {
        Sensor sensor = ensureSensorExists();
        if (reading == null) {
            throw new BadRequestException("Reading payload is required.");
        }
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor " + sensorId + " is in MAINTENANCE and cannot accept readings.");
        }
        // Default id and time if client omitted them
        if (reading.getId() == null || reading.getId().isBlank()) {
            reading.setId(UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() <= 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }
        CampusStore.readingsFor(sensorId).add(reading);
        sensor.setCurrentValue(reading.getValue()); // Latest snapshot on sensor
        return Response.status(Response.Status.CREATED).entity(reading).build();
    }

    private Sensor ensureSensorExists() {
        Sensor sensor = CampusStore.sensors().get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }
        return sensor;
    }
}
