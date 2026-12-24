package org.acme;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.bson.types.ObjectId;

import java.util.List;

@Path("/movies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MovieResource {

    static final int MAX_MOVIES_PER_VISITOR = 100;

    @Inject
    MovieRepository movieRepository;

    @Inject
    VisitorCookie visitorCookie;

    @Inject
    SampleMovies sampleMovies;

    @GET
    public List<Movie> getAll() {
        String visitor = visitorCookie.currentVisitor();
        sampleMovies.addOnFirstVisit(visitor);
        return movieRepository.listFor(visitor);
    }

    @GET
    @Path("/{id}")
    public Movie getById(@PathParam("id") String id) {
        return findOwnMovie(id);
    }

    @GET
    @Path("/title/{title}")
    public List<Movie> getByTitle(@PathParam("title") String title) {
        return movieRepository.listByTitle(visitorCookie.currentVisitor(), title);
    }

    @GET
    @Path("/category/{category}")
    public List<Movie> getByCategory(@PathParam("category") String category) {
        return movieRepository.listByCategory(visitorCookie.currentVisitor(), category);
    }

    @POST
    public Response create(@NotNull @Valid MovieRequest request) {
        String visitor = visitorCookie.currentVisitor();
        if (movieRepository.countFor(visitor) >= MAX_MOVIES_PER_VISITOR) {
            throw error(Response.Status.CONFLICT, "Movie limit reached: " + MAX_MOVIES_PER_VISITOR);
        }
        Movie movie = new Movie(visitor, request.title().strip(), request.category().strip(), request.duration());
        movieRepository.persist(movie);
        return Response.status(Response.Status.CREATED).entity(movie).build();
    }

    @PUT
    @Path("/{id}")
    public Movie update(@PathParam("id") String id, @NotNull @Valid MovieRequest request) {
        Movie movie = findOwnMovie(id);
        movie.title = request.title().strip();
        movie.category = request.category().strip();
        movie.duration = request.duration();
        movieRepository.update(movie);
        return movie;
    }

    @DELETE
    @Path("/{id}")
    public void delete(@PathParam("id") String id) {
        if (!movieRepository.deleteFor(visitorCookie.currentVisitor(), parseId(id))) {
            throw notFound();
        }
    }

    private Movie findOwnMovie(String id) {
        Movie movie = movieRepository.findFor(visitorCookie.currentVisitor(), parseId(id));
        if (movie == null) {
            throw notFound();
        }
        return movie;
    }

    private static ObjectId parseId(String id) {
        if (!ObjectId.isValid(id)) {
            throw error(Response.Status.BAD_REQUEST, "Invalid movie ID");
        }
        return new ObjectId(id);
    }

    private static WebApplicationException notFound() {
        return error(Response.Status.NOT_FOUND, "Movie not found");
    }

    private static WebApplicationException error(Response.Status status, String message) {
        return new WebApplicationException(
                Response.status(status).type(MediaType.TEXT_PLAIN).entity(message).build());
    }
}
