package br.com.arquivolivre.otelquarkus.resource;

import br.com.arquivolivre.otelquarkus.service.UserPageService;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

/** REST endpoint for paginated user listing. */
@Path("/api/users/page")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "User Management", description = "CRUD operations for users")
public class UserPageResource {

    @Inject UserPageService userPageService;

    @GET
    @Operation(summary = "Get users page", description = "One page of users ordered by id")
    public Response getPage(
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size) {
        if (page < 0 || size < 1 || size > 100) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "page must be >= 0 and size must be between 1 and 100");
            error.put("timestamp", String.valueOf(System.currentTimeMillis()));
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }
        return Response.ok(userPageService.getUsersPage(page, size)).build();
    }
}
