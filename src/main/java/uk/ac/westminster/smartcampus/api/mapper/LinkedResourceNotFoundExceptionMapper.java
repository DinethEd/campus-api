package uk.ac.westminster.smartcampus.api.mapper;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import uk.ac.westminster.smartcampus.api.dto.ApiError;
import uk.ac.westminster.smartcampus.api.exception.LinkedResourceNotFoundException;

/** e.g. sensor points at a room id that does not exist — HTTP 422. */
@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {
    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(LinkedResourceNotFoundException exception) {
        ApiError error = new ApiError(
                "LINKED_RESOURCE_NOT_FOUND",
                exception.getMessage(),
                422,
                System.currentTimeMillis(),
                uriInfo != null ? uriInfo.getRequestUri().getPath() : null);
        return Response.status(422)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}
