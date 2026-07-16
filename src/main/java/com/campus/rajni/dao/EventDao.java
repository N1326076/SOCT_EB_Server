package com.campus.rajni.dao;

import com.campus.rajni.config.MongoConnection;
import com.campus.rajni.dto.EventSearchCriteria;
import com.campus.rajni.model.Event;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class EventDao {

    private final MongoCollection<Document> collection;

    public EventDao() {
        this.collection = MongoConnection.getDatabase().getCollection("events");
    }

    public Event insert(Event event) {
        Document doc = event.toDocument();
        collection.insertOne(doc);
        event.setId(doc.getObjectId("_id").toHexString());
        return event;
    }

    public Event findById(String id) {
        if (!ObjectId.isValid(id)) return null;
        return Event.fromDocument(collection.find(Filters.eq("_id", new ObjectId(id))).first());
    }

    public List<Event> findAll() {
        List<Event> results = new ArrayList<>();
        for (Document doc : collection.find()) results.add(Event.fromDocument(doc));
        return results;
    }

    public List<Event> findByPublisherId(String publisherId) {
        List<Event> results = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("publisherId", publisherId))) {
            results.add(Event.fromDocument(doc));
        }
        return results;
    }

    public boolean update(String id, Document setFields) {
        var result = collection.updateOne(
                Filters.eq("_id", new ObjectId(id)),
                new Document("$set", setFields));
        return result.getModifiedCount() > 0;
    }

    public boolean setLocation(String id, double lat, double lng) {
        return update(id, new Document("location", new Document("lat", lat).append("lng", lng)));
    }

    /** Atomic: only adds the attendee if there's still room. Returns false if event is full. */
    public boolean addAttendee(String eventId, String studentId) {
        var result = collection.updateOne(
                Filters.and(
                        Filters.eq("_id", new ObjectId(eventId)),
                        Filters.expr(new Document("$lt", List.of("$currentAttendees", "$maxAttendees")))
                ),
                List.of(
                        new Document("$push", new Document("attendeeIds", studentId)),
                        new Document("$set", new Document("currentAttendees",
                                new Document("$add", List.of("$currentAttendees", 1))))
                )
        );
        return result.getModifiedCount() > 0;
    }

    public boolean removeAttendee(String eventId, String studentId) {
        var result = collection.updateOne(
                Filters.eq("_id", new ObjectId(eventId)),
                List.of(
                        new Document("$pull", new Document("attendeeIds", studentId)),
                        new Document("$set", new Document("currentAttendees",
                                new Document("$max", List.of(0,
                                        new Document("$subtract", List.of("$currentAttendees", 1))))))
                )
        );
        return result.getModifiedCount() > 0;
    }

    public boolean delete(String id) {
        return collection.deleteOne(Filters.eq("_id", new ObjectId(id))).getDeletedCount() > 0;
    }

    public boolean incrementFavouriteCount(String eventId, int delta) {
        var result = collection.updateOne(
                Filters.eq("_id", new ObjectId(eventId)),
                new Document("$inc", new Document("favouriteCount", delta)));
        return result.getModifiedCount() > 0;
    }

    /** Combines any subset of filters supplied on EventSearchCriteria (assignment part A-c). */
    public List<Event> search(EventSearchCriteria c) {
        List<Bson> filters = new ArrayList<>();

        if (notBlank(c.getType())) filters.add(Filters.regex("type", Pattern.quote(c.getType()), "i"));
        if (notBlank(c.getVenue())) filters.add(Filters.regex("venue", Pattern.quote(c.getVenue()), "i"));
        if (notBlank(c.getKeyword())) filters.add(Filters.regex("title", Pattern.quote(c.getKeyword()), "i"));
        if (c.getFromDate() != null) filters.add(Filters.gte("date", c.getFromDate()));
        if (c.getToDate() != null) filters.add(Filters.lte("date", c.getToDate()));

        if (Boolean.TRUE.equals(c.getFreeOnly())) {
            filters.add(Filters.eq("cost", 0.0));
        } else if (c.getMaxCost() != null) {
            filters.add(Filters.lte("cost", c.getMaxCost()));
        }

        if (Boolean.TRUE.equals(c.getAvailableOnly())) {
            filters.add(Filters.expr(new Document("$lt", List.of("$currentAttendees", "$maxAttendees"))));
        }

        Bson combined = filters.isEmpty() ? new Document() : Filters.and(filters);

        String sortField = "cost".equals(c.getSortBy()) ? "cost"
                : "title".equals(c.getSortBy()) ? "title"
                : "date";
        Bson sort = "desc".equalsIgnoreCase(c.getSortDir())
                ? Sorts.descending(sortField)
                : Sorts.ascending(sortField);

        FindIterable<Document> cursor = collection.find(combined).sort(sort);
        List<Event> results = new ArrayList<>();
        for (Document doc : cursor) {
            Event e = Event.fromDocument(doc);
            if (c.getLat() != null && c.getLng() != null && c.getRadiusKm() != null && e.getLocation() != null) {
                double dist = haversineKm(c.getLat(), c.getLng(), e.getLocation().getLat(), e.getLocation().getLng());
                if (dist > c.getRadiusKm()) continue;
            }
            results.add(e);
        }
        return results;
    }

    private boolean notBlank(String s) { return s != null && !s.isBlank(); }

    private double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
