package uk.ac.westminster.smartcampus;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.CountDownLatch;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import uk.ac.westminster.smartcampus.api.filter.ApiLoggingFilter;
import uk.ac.westminster.smartcampus.api.mapper.GenericExceptionMapper;
import uk.ac.westminster.smartcampus.api.mapper.LinkedResourceNotFoundExceptionMapper;
import uk.ac.westminster.smartcampus.api.mapper.RoomNotEmptyExceptionMapper;
import uk.ac.westminster.smartcampus.api.mapper.SensorUnavailableExceptionMapper;
import uk.ac.westminster.smartcampus.api.resource.DiscoveryResource;
import uk.ac.westminster.smartcampus.api.resource.SensorResource;
import uk.ac.westminster.smartcampus.api.resource.SensorRoomResource;
import uk.ac.westminster.smartcampus.api.resource.TestingResource;

/** Entry point: starts the Grizzly HTTP server and Jersey REST API. */
public class Main {

    // Listen on all interfaces; path prefix for every REST resource
    private static final String BASE_URI = "http://0.0.0.0:8080/api/v1/";

    /** Builds Jersey config and creates the HTTP server (not started yet). */
    public static HttpServer startServer() {
        ResourceConfig config = new ResourceConfig()
                // REST endpoints
                .register(DiscoveryResource.class)
                .register(SensorRoomResource.class)
                .register(SensorResource.class)
                .register(TestingResource.class)
                // Log each request
                .register(ApiLoggingFilter.class)
                // Map domain exceptions to HTTP responses
                .register(RoomNotEmptyExceptionMapper.class)
                .register(LinkedResourceNotFoundExceptionMapper.class)
                .register(SensorUnavailableExceptionMapper.class)
                .register(GenericExceptionMapper.class)
                // JSON via Jackson
                .packages("org.glassfish.jersey.jackson");
        // false = do not start automatically; main() calls server.start()
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), config, false);
    }

    /** Starts the server, prints URLs, and blocks until the JVM exits. */
    public static void main(String[] args) throws IOException, InterruptedException {
        HttpServer server = startServer();
        // Graceful shutdown when the JVM exits (Ctrl+C, IDE stop, etc.)
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));

        server.start();
        System.out.println("Smart Campus API started.");
        System.out.println("Discovery: http://localhost:8080/api/v1");
        System.out.println("Rooms:     http://localhost:8080/api/v1/rooms");
        System.out.println("Sensors:   http://localhost:8080/api/v1/sensors");

        // Keep process alive in IDE runs where stdin may be unavailable/closed.
        new CountDownLatch(1).await();
    }
}
