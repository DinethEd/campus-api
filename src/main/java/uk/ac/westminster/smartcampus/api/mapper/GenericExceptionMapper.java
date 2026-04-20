package uk.ac.westminster.smartcampus.api.mapper;

import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import uk.ac.westminster.smartcampus.api.dto.ApiError;

/** Fallback mapper: JAX-RS errors pass through; anything else becomes 500 JSON. */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOGGER = Logger.getLogger(GenericExceptionMapper.class.getName());

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {
        // BadRequest, NotFound, etc. already carry the right HTTP status
        if (exception instanceof WebApplicationException webException) {
            int status = webException.getResponse().getStatus();
            String reason = webException.getMessage() == null || webException.getMessage().isBlank()
                    ? "Request failed."
                    : webException.getMessage();
            ApiError passthroughError = new ApiError(
                    "HTTP_" + status,
                    reason,
                    status,
                    System.currentTimeMillis(),
                    uriInfo != null ? uriInfo.getRequestUri().getPath() : null);
            return Response.status(status)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(passthroughError)
                    .build();
        }

        // Unhandled checked/unchecked errors
        LOGGER.log(Level.SEVERE, "Unexpected server error", exception);
        ApiError error = new ApiError(
                "INTERNAL_ERROR",
                "An unexpected error occurred.",
                Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                System.currentTimeMillis(),
                uriInfo != null ? uriInfo.getRequestUri().getPath() : null);
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
