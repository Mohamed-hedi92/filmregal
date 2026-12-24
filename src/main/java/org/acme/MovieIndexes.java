package org.acme;

import com.mongodb.client.model.Indexes;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class MovieIndexes {

    void create(@Observes StartupEvent event, MovieRepository movies) {
        movies.mongoCollection().createIndex(Indexes.ascending("visitor"));
    }
}
