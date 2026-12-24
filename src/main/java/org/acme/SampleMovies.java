package org.acme;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.bson.Document;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;

/** Stellt neuen Besuchern der Live-Demo ein paar Filme ins Regal, damit es nicht leer ist. */
@ApplicationScoped
public class SampleMovies {

    @ConfigProperty(name = "filmregal.sample-movies")
    boolean enabled;

    @ConfigProperty(name = "quarkus.mongodb.database")
    String database;

    @Inject
    MongoClient mongo;

    @Inject
    MovieRepository movies;

    /** Wer seine Beispielfilme löscht, bekommt sie nicht wieder: Jeder Besucher wird einmal vermerkt. */
    public void addOnFirstVisit(String visitor) {
        if (!enabled || !isFirstVisit(visitor)) {
            return;
        }
        movies.persist(List.of(
                new Movie(visitor, "Metropolis", "Science-Fiction", 153),
                new Movie(visitor, "Lola rennt", "Thriller", 81),
                new Movie(visitor, "Good Bye, Lenin!", "Komödie", 121),
                new Movie(visitor, "Das Leben der Anderen", "Drama", 137),
                new Movie(visitor, "Das Boot", "Drama", 149),
                new Movie(visitor, "Inception", "Science-Fiction", 148)));
    }

    /** Die ID ist eindeutig, deshalb gelingt das Einfügen auch bei gleichzeitigen Anfragen nur einmal. */
    private boolean isFirstVisit(String visitor) {
        MongoCollection<Document> visitors = mongo.getDatabase(database).getCollection("visitors");
        try {
            visitors.insertOne(new Document("_id", visitor));
            return true;
        } catch (MongoWriteException e) {
            if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
                return false;
            }
            throw e;
        }
    }
}
