package org.acme;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.mongodb.panache.PanacheMongoEntity;
import io.quarkus.mongodb.panache.common.MongoEntity;

@MongoEntity(collection = "movies")
public class Movie extends PanacheMongoEntity {

    /** Kennung des Besuchers, dem der Film gehört. Sie verlässt den Server nie. */
    @JsonIgnore
    public String visitor;

    public String title;
    public String category;
    public int duration;

    public Movie() {
    }

    public Movie(String visitor, String title, String category, int duration) {
        this.visitor = visitor;
        this.title = title;
        this.category = category;
        this.duration = duration;
    }
}
