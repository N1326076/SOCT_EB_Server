package com.campus.rajni.dao;

import com.campus.rajni.config.MongoConnection;
import com.campus.rajni.dto.EventSearchCriteria;
import com.campus.rajni.model.Event;
import com.campus.rajni.util.DateTimeUtil;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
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
        Document update = new Document("$push", new Document("attendeeIds", studentId))
                .append("$inc", new Document("currentAttendees", 1));

        var result = collection.updateOne(
                Filters.and(
                        Filters.eq("_id", new ObjectId(eventId)),
                        Filters.expr(new Document("$lt", List.of("$currentAttendees", "$maxAttendees")))
                ),
                update
        );
        return result.getModifiedCount() > 0;
    }

    public boolean removeAttendee(String eventId, String studentId) {
        Document update = new Document("$pull", new Document("attendeeIds", studentId))
                .append("$inc", new Document("currentAttendees", -1));

        var result = collection.updateOne(
                Filters.and(
                        Filters.eq("_id", new ObjectId(eventId)),
                        Filters.gt("currentAttendees", 0)
                ),
                update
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

        if (Boolean.TRUE.equals(c.getFreeOnly())) {
            filters.add(Filters.eq("cost", 0.0));
        } else if (c.getMaxCost() != null) {
            filters.add(Filters.lte("cost", c.getMaxCost()));
        }

        if (Boolean.TRUE.equals(c.getAvailableOnly())) {
            filters.add(Filters.expr(new Document("$lt", List.of("$currentAttendees", "$maxAttendees"))));
        }

        Bson combined = filters.isEmpty() ? new Document() : Filters.and(filters);

        FindIterable<Document> cursor = collection.find(combined);
        List<Event> results = new ArrayList<>();
        for (Document doc : cursor) {
            results.add(Event.fromDocument(doc));
        }

        results = applyDateRange(results, c.getFromDate(), c.getToDate());
        results = applyRadiusFilter(results, c);
        sortResults(results, c.getSortBy(), c.getSortDir());

        return results;
    }

    private List<Event> applyDateRange(List<Event> events, String fromDate, String toDate) {
        var from = DateTimeUtil.tryParseDate(fromDate);
        var to = DateTimeUtil.tryParseDate(toDate);
        if (from == null && to == null) return events;

        List<Event> filtered = new ArrayList<>();
        for (Event e : events) {
            var eventDate = DateTimeUtil.tryParseDate(e.getEventDate());
            if (eventDate == null) continue; // skip events with unparseable/missing dates
            if (from != null && eventDate.isBefore(from)) continue;
            if (to != null && eventDate.isAfter(to)) continue;
            filtered.add(e);
        }
        return filtered;
    }

    private List<Event> applyRadiusFilter(List<Event> events, EventSearchCriteria c) {
        if (c.getLat() == null || c.getLng() == null || c.getRadiusKm() == null) return events;

        List<Event> filtered = new ArrayList<>();
        for (Event e : events) {
            if (e.getLocation() == null) continue;
            double dist = haversineKm(c.getLat(), c.getLng(), e.getLocation().getLat(), e.getLocation().getLng());
            if (dist <= c.getRadiusKm()) filtered.add(e);
        }
        return filtered;
    }

    private void sortResults(List<Event> events, String sortBy, String sortDir) {
        Comparator<Event> comparator = switch (sortBy == null ? "date" : sortBy) {
            case "cost" -> Comparator.comparing(Event::getCost, Comparator.nullsLast(Comparator.naturalOrder()));
            case "title" -> Comparator.comparing(Event::getTitle, Comparator.nullsLast(Comparator.naturalOrder()));
            default -> Comparator.comparing(
                    (Event e) -> {
                        LocalDateTime dt = DateTimeUtil.tryParseDateTime(e.getEventDate(), e.getEventTime());
                        return dt != null ? dt : LocalDateTime.MAX; // unparseable dates sort last
                    });
        };
        if ("desc".equalsIgnoreCase(sortDir)) comparator = comparator.reversed();
        events.sort(comparator);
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