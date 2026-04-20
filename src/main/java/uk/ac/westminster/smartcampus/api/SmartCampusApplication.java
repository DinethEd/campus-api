package uk.ac.westminster.smartcampus.api;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/** JAX-RS application: base path for resources when deployed as a WAR/servlet app. */
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
}
