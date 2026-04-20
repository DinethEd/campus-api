package uk.ac.westminster.smartcampus.api.resource;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import uk.ac.westminster.smartcampus.api.exception.RoomNotEmptyException;
import uk.ac.westminster.smartcampus.model.Room;
import uk.ac.westminster.smartcampus.store.CampusStore;

/** List, create, fetch, and delete rooms (in-memory store). */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SensorRoomResource {

    @GET
    public Collection<Room> getAllRooms() {
        return CampusStore.rooms().values();
    }

    @POST
    public Response createRoom(Room room, @Context UriInfo uriInfo) {
        if (room == null || room.getId() == null || room.getId().isBlank()) {
            throw new BadRequestException("Room id is required.");
        }
        if (CampusStore.rooms().containsKey(room.getId())) {
            throw new ClientErrorException("Room already exists: " + room.getId(), Response.Status.CONFLICT);
        }
        // Avoid null list when JSON omits sensorIds
        if (room.getSensorIds() == null) {
            room.setSensorIds(new ArrayList<>());
        }
        CampusStore.rooms().put(room.getId(), room);
        URI location = uriInfo.getAbsolutePathBuilder().path(room.getId()).build();
        return Response.created(location).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    public Room getRoomById(@PathParam("roomId") String roomId) {
        Room room = CampusStore.rooms().get(roomId);
        if (room == null) {
            throw new NotFoundException("Room not found: " + roomId);
        }
        return room;
    }

    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = CampusStore.rooms().get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException("Room " + roomId + " cannot be deleted because sensors are still assigned.");
        }
        CampusStore.rooms().remove(roomId);
        return Response.noContent().build();
    }
}
