package uk.ac.westminster.smartcampus.api;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/** JAX-RS application: base path for resources when deployed as a WAR/servlet app. */
@ApplicationPath("/v1")
public class SmartCampusApplication extends Application {
}
