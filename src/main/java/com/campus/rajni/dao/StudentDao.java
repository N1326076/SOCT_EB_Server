package com.campus.rajni.dao;

import com.campus.rajni.config.MongoConnection;
import com.campus.rajni.model.Student;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import org.bson.Document;
import org.bson.types.ObjectId;

public class StudentDao {

    private final MongoCollection<Document> collection;

    public StudentDao() {
        this.collection = MongoConnection.getDatabase().getCollection("students");
        collection.createIndex(Indexes.ascending("email"), new IndexOptions().unique(true));
    }

    public Student insert(Student student) {
        Document doc = student.toDocument();
        collection.insertOne(doc);
        student.setId(doc.getObjectId("_id").toHexString());
        return student;
    }

    public Student findById(String id) {
        if (!ObjectId.isValid(id)) return null;
        return Student.fromDocument(collection.find(Filters.eq("_id", new ObjectId(id))).first());
    }

    public Student findByEmail(String email) {
        return Student.fromDocument(collection.find(Filters.eq("email", email)).first());
    }

    public boolean existsByEmail(String email) {
        return collection.countDocuments(Filters.eq("email", email)) > 0;
    }

    public boolean addBookedEvent(String studentId, String eventId) {
        var result = collection.updateOne(
                Filters.eq("_id", new ObjectId(studentId)),
                new Document("$addToSet", new Document("bookedEventIds", eventId)));
        return result.getModifiedCount() > 0;
    }

    public boolean removeBookedEvent(String studentId, String eventId) {
        var result = collection.updateOne(
                Filters.eq("_id", new ObjectId(studentId)),
                new Document("$pull", new Document("bookedEventIds", eventId)));
        return result.getModifiedCount() > 0;
    }

    /** Purple-only feature: bookmarking. Returns false if already favourited or student missing. */
    public boolean addFavourite(String studentId, String eventId) {
        Student existing = findById(studentId);
        if (existing == null || existing.getFavouriteEventIds().contains(eventId)) return false;
        var result = collection.updateOne(
                Filters.eq("_id", new ObjectId(studentId)),
                new Document("$addToSet", new Document("favouriteEventIds", eventId)));
        return result.getModifiedCount() > 0;
    }

    public boolean removeFavourite(String studentId, String eventId) {
        var result = collection.updateOne(
                Filters.eq("_id", new ObjectId(studentId)),
                new Document("$pull", new Document("favouriteEventIds", eventId)));
        return result.getModifiedCount() > 0;
    }
}
