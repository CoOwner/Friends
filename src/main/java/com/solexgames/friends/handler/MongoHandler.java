package com.solexgames.friends.handler;

import com.mongodb.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import lombok.Getter;
import lombok.Setter;
import org.bson.Document;

/**
 * @author GrowlyX
 * @since 6/22/2021
 */

@Getter
@Setter
public class MongoHandler {

    private MongoClient client;
    private MongoDatabase database;

    private MongoCollection<Document> playerCollection;

    public MongoHandler() {
        this.client = new MongoClient("172.19.0.1", 27017);

        this.database = this.client.getDatabase("OGSoftware");
        this.playerCollection = this.database.getCollection("friends_prod");
    }
}
