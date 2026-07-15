package com.campus.rajni.config;

import com.campus.rajni.util.PropertiesLoader;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

// Created this class to get the Mongo DB Connection
// Will return the database client object
public class MongoConnection {

    private static MongoClient mongoClient;

    public static synchronized MongoDatabase getDatabase() {

        String databaseName = PropertiesLoader.getProperty("mongodb.database");

        if (mongoClient == null) {
            String uri = PropertiesLoader.getProperty("mongodb.uri");
            mongoClient = MongoClients.create(uri);
        }

        return mongoClient.getDatabase(databaseName);
    }
}
