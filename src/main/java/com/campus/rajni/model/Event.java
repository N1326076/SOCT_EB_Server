package com.campus.rajni.model;

import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;

public class Event {

    private String id;
    private String publisherId;
    private String title;
    private String type;

    private String eventDate;
    private String eventTime;

    private String venue;
    private String venueAddress;
    private Double cost = 0.0;
    private Integer maxAttendees;
    private Integer currentAttendees = 0;
    private List<String> attendeeIds = new ArrayList<>();
    private GeoPoint location;
    private String source = "LOCAL"; // LOCAL | SKIDDLE
    private String externalId;
    private Integer favouriteCount = 0; // how many students bookmarked this event

    public Document toDocument() {
        Document doc = new Document();
        if (id != null) doc.append("_id", new ObjectId(id));
        doc.append("publisherId", publisherId)
           .append("title", title)
           .append("type", type)
           .append("eventDate", eventDate)
           .append("eventTime", eventTime)
           .append("venue", venue)
           .append("venueAddress", venueAddress)
           .append("cost", cost)
           .append("maxAttendees", maxAttendees)
           .append("currentAttendees", currentAttendees)
           .append("attendeeIds", attendeeIds)
           .append("source", source)
           .append("externalId", externalId)
           .append("favouriteCount", favouriteCount);
        if (location != null) {
            doc.append("location", new Document("lat", location.getLat()).append("lng", location.getLng()));
        }
        return doc;
    }

    @SuppressWarnings("unchecked")
    public static Event fromDocument(Document doc) {
        if (doc == null) return null;
        Event e = new Event();
        e.setId(doc.getObjectId("_id").toHexString());
        e.setPublisherId(doc.getString("publisherId"));
        e.setTitle(doc.getString("title"));
        e.setType(doc.getString("type"));
        e.setEventDate(doc.getString("eventDate"));
        e.setEventTime(doc.getString("eventTime"));
        e.setVenue(doc.getString("venue"));
        e.setVenueAddress(doc.getString("venueAddress"));
        e.setCost(doc.getDouble("cost"));
        e.setMaxAttendees(doc.getInteger("maxAttendees"));
        e.setCurrentAttendees(doc.getInteger("currentAttendees", 0));

        Object attendees = doc.get("attendeeIds");
        if (attendees instanceof List<?> list) e.setAttendeeIds((List<String>) list);

        e.setSource(doc.getString("source"));
        e.setExternalId(doc.getString("externalId"));
        e.setFavouriteCount(doc.getInteger("favouriteCount", 0));

        Document loc = doc.get("location", Document.class);
        if (loc != null) e.setLocation(new GeoPoint(loc.getDouble("lat"), loc.getDouble("lng")));
        return e;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPublisherId() { return publisherId; }
    public void setPublisherId(String publisherId) { this.publisherId = publisherId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }
    public String getEventTime() { return eventTime; }
    public void setEventTime(String eventTime) { this.eventTime = eventTime; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getVenueAddress() { return venueAddress; }
    public void setVenueAddress(String venueAddress) { this.venueAddress = venueAddress; }
    public Double getCost() { return cost; }
    public void setCost(Double cost) { this.cost = cost; }
    public Integer getMaxAttendees() { return maxAttendees; }
    public void setMaxAttendees(Integer maxAttendees) { this.maxAttendees = maxAttendees; }
    public Integer getCurrentAttendees() { return currentAttendees; }
    public void setCurrentAttendees(Integer currentAttendees) { this.currentAttendees = currentAttendees; }
    public List<String> getAttendeeIds() { return attendeeIds; }
    public void setAttendeeIds(List<String> attendeeIds) { this.attendeeIds = attendeeIds; }
    public GeoPoint getLocation() { return location; }
    public void setLocation(GeoPoint location) { this.location = location; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }
    public Integer getFavouriteCount() { return favouriteCount; }
    public void setFavouriteCount(Integer favouriteCount) { this.favouriteCount = favouriteCount; }
}