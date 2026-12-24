package org.acme;

import io.quarkus.mongodb.panache.PanacheMongoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.bson.types.ObjectId;

import java.util.List;

/** Jede Abfrage ist auf einen Besucher beschränkt, damit niemand fremde Filme sieht oder ändert. */
@ApplicationScoped
public class MovieRepository implements PanacheMongoRepository<Movie> {

    public List<Movie> listFor(String visitor) {
        return list("visitor", visitor);
    }

    public List<Movie> listByTitle(String visitor, String title) {
        return list("visitor = ?1 and title = ?2", visitor, title);
    }

    public List<Movie> listByCategory(String visitor, String category) {
        return list("visitor = ?1 and category = ?2", visitor, category);
    }

    public Movie findFor(String visitor, ObjectId id) {
        return find("visitor = ?1 and _id = ?2", visitor, id).firstResult();
    }

    public long countFor(String visitor) {
        return count("visitor", visitor);
    }

    public boolean deleteFor(String visitor, ObjectId id) {
        return delete("visitor = ?1 and _id = ?2", visitor, id) > 0;
    }
}
