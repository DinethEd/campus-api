package uk.ac.westminster.smartcampus.api.resource;

import java.net.URI;
import java.util.Collection;
import java.util.Locale;
import java.util.stream.Collectors;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import uk.ac.westminster.smartcampus.api.exception.LinkedResourceNotFoundException;
import uk.ac.westminster.smartcampus.model.Room;
import uk.ac.westminster.smartcampus.model.Sensor;
import uk.ac.westminster.smartcampus.store.CampusStore;

/** CRUD and listing for sensors; sub-resource for readings. */
@Path("/sensors")
@Produces(MediaType.APPLICATION_JSON)
public class SensorResource {

    @GET
    public Collection<Sensor> getSensors(@QueryParam("type") String type) {
        // Optional filter by sensor type (case-insensitive)
        if (type == null || type.isBlank()) {
            return CampusStore.sensors().values();
        }
        String normalized = type.toLowerCase(Locale.ROOT);
        return CampusStore.sensors().values().stream()
                .filter(sensor -> sensor.getType() != null && sensor.getType().toLowerCase(Locale.ROOT).equals(normalized))
                .collect(Collectors.toList());
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor, @Context UriInfo uriInfo) {
        if (sensor == null || sensor.getId() == null || sensor.getId().isBlank()) {
            throw new BadRequestException("Sensor id is required.");
        }
        if (CampusStore.sensors().containsKey(sensor.getId())) {
            throw new ClientErrorException("Sensor already exists: " + sensor.getId(), Response.Status.CONFLICT);
        }
        if (sensor.getRoomId() == null || sensor.getRoomId().isBlank()) {
            throw new BadRequestException("roomId is required to link sensor to a room.");
        }
        Room linkedRoom = CampusStore.rooms().get(sensor.getRoomId());
        if (linkedRoom == null) {
            throw new LinkedResourceNotFoundException("Sensor references non-existent room: " + sensor.getRoomId());
        }
        CampusStore.sensors().put(sensor.getId(), sensor);
        // Keep room’s sensor list in sync
        if (!linkedRoom.getSensorIds().contains(sensor.getId())) {
            linkedRoom.getSensorIds().add(sensor.getId());
        }

        URI location = uriInfo.getAbsolutePathBuilder().path(sensor.getId()).build();
        return Response.created(location).entity(sensor).build();
    }

    @GET
    @Path("/{sensorId}")
    public Sensor getSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = CampusStore.sensors().get(sensorId);
        if (sensor == null) {
            throw new NotFoundException("Sensor not found: " + sensorId);
        }
        return sensor;
    }

    @Path("/{sensorId}/readings")
    public SensorReadingResource sensorReadingResource(@PathParam("sensorId") String sensorId) {
        // Delegates to /sensors/{id}/readings
        return new SensorReadingResource(sensorId);
    }
}
