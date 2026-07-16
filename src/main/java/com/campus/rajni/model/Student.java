package com.campus.rajni.model;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class Student {

    private String id;
    private String fullName;
    private String email;
    private String passwordHash;
    private String studentNumber;
    private List<String> bookedEventIds = new ArrayList<>();
    private List<String> favouriteEventIds = new ArrayList<>(); // Purple-only feature: bookmarking
    private Instant createdAt;
    private Instant updatedAt;

    public Document toDocument() {
        Document doc = new Document();
        if (id != null) doc.append("_id", new ObjectId(id));
        doc.append("fullName", fullName)
           .append("email", email)
           .append("passwordHash", passwordHash)
           .append("studentNumber", studentNumber)
           .append("bookedEventIds", bookedEventIds)
           .append("favouriteEventIds", favouriteEventIds)
           .append("createdAt", createdAt != null ? createdAt : Instant.now())
           .append("updatedAt", Instant.now());
        return doc;
    }

    @SuppressWarnings("unchecked")
    public static Student fromDocument(Document doc) {
        if (doc == null) return null;
        Student s = new Student();
        s.setId(doc.getObjectId("_id").toHexString());
        s.setFullName(doc.getString("fullName"));
        s.setEmail(doc.getString("email"));
        s.setPasswordHash(doc.getString("passwordHash"));
        s.setStudentNumber(doc.getString("studentNumber"));
        Object booked = doc.get("bookedEventIds");
        if (booked instanceof List<?> list) s.setBookedEventIds((List<String>) list);
        Object favs = doc.get("favouriteEventIds");
        if (favs instanceof List<?> list) s.setFavouriteEventIds((List<String>) list);
        s.setCreatedAt(doc.get("createdAt", Instant.class));
        s.setUpdatedAt(doc.get("updatedAt", Instant.class));
        return s;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
    public List<String> getBookedEventIds() { return bookedEventIds; }
    public void setBookedEventIds(List<String> bookedEventIds) { this.bookedEventIds = bookedEventIds; }
    public List<String> getFavouriteEventIds() { return favouriteEventIds; }
    public void setFavouriteEventIds(List<String> favouriteEventIds) { this.favouriteEventIds = favouriteEventIds; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
