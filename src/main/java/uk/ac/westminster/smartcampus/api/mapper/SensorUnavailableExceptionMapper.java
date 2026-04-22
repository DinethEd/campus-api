package uk.ac.westminster.smartcampus.api.mapper;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import uk.ac.westminster.smartcampus.api.dto.ApiError;
import uk.ac.westminster.smartcampus.api.exception.SensorUnavailableException;

/** e.g. sensor in MAINTENANCE cannot accept readings — HTTP 403. */
@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(SensorUnavailableException exception) {
        ApiError error = new ApiError(
                "SENSOR_UNAVAILABLE",
                exception.getMessage(),
                Response.Status.FORBIDDEN.getStatusCode(),
                System.currentTimeMillis(),
                uriInfo != null ? uriInfo.getRequestUri().getPath() : null);
        return Response.status(Response.Status.FORBIDDEN)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
