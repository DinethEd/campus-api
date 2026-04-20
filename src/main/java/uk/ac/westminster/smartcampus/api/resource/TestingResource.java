package uk.ac.westminster.smartcampus.api.resource;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/** Endpoints used to verify error handling (not for production use). */
@Path("/testing")
@Produces(MediaType.APPLICATION_JSON)
public class TestingResource {

    @GET
    @Path("/errors/500")
    public String trigger500() {
        // Intentional failure to exercise the global exception mapper
        throw new RuntimeException("Intentional test error for global mapper verification.");
    }
}
