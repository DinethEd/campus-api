package uk.ac.westminster.smartcampus.api.resource;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

/** GET /v1 - API name, version, and hypermedia-style links. */
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    @GET
    public Map<String, Object> discover() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("name", "Smart Campus Sensor & Room Management API");
        response.put("version", "v1");
        response.put("contact", "hamed.hamzeh@westminster.ac.uk");

        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", "/v1");
        links.put("rooms", "/v1/rooms");
        links.put("sensors", "/v1/sensors");
        response.put("links", links);

        return response;
    }
}
