package com.campus.rajni.resource;

import com.campus.rajni.dao.EventDao;
import com.campus.rajni.dao.StudentDao;
import com.campus.rajni.dto.BookingRequest;
import com.campus.rajni.dto.CreateEventRequest;
import com.campus.rajni.dto.EventSearchCriteria;
import com.campus.rajni.model.Event;
import com.campus.rajni.model.GeoPoint;
import com.campus.rajni.model.Student;
import com.campus.rajni.service.ExternalApiService;
import com.campus.rajni.util.DateTimeUtil;
import org.bson.Document;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;

@Path("/events")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class EventResource {

    private final EventDao eventDao = new EventDao();
    private final StudentDao studentDao = new StudentDao();
    private final ExternalApiService externalApiService = new ExternalApiService();

    @POST
    public Response createEvent(CreateEventRequest request) {

        if (request == null
                || request.getPublisherId() == null || request.getPublisherId().isBlank()
                || request.getTitle() == null || request.getTitle().isBlank()
                || request.getType() == null || request.getType().isBlank()
                || request.getEventDate() == null || request.getEventDate().isBlank()
                || request.getVenue() == null || request.getVenue().isBlank()
                || request.getMaxAttendees() == null) {
            return badRequest("publisherId, title, type, eventDate, venue and maxAttendees are required");
        }

        if (!DateTimeUtil.isValidDate(request.getEventDate())) {
            return badRequest("eventDate must be in the format dd-MMM-yyyy, e.g. 14-Apr-2026");
        }
        if (request.getEventTime() != null && !request.getEventTime().isBlank()
                && !DateTimeUtil.isValidTime(request.getEventTime())) {
            return badRequest("eventTime must be in the format HH.mm, e.g. 14.00");
        }

        if (request.getMaxAttendees() < 1) {
            return badRequest("maxAttendees must be at least 1");
        }
        if (request.getCost() != null && request.getCost() < 0) {
            return badRequest("cost cannot be negative");
        }

        Student publisher = studentDao.findById(request.getPublisherId());
        if (publisher == null) {
            return notFound("Publisher student not found");
        }

        Event event = new Event();
        event.setPublisherId(request.getPublisherId());
        event.setTitle(request.getTitle());
        event.setType(request.getType());
        event.setEventDate(request.getEventDate());
        event.setEventTime(request.getEventTime());
        event.setVenue(request.getVenue());
        event.setVenueAddress(request.getVenueAddress());
        event.setCost(request.getCost());
        event.setMaxAttendees(request.getMaxAttendees());
        event.setSource("LOCAL");

        eventDao.insert(event);

        if (request.getVenueAddress() != null && !request.getVenueAddress().isBlank()) {
            try {
                GeoPoint point = externalApiService.geocodeAddress(request.getVenueAddress());
                if (point != null) {
                    eventDao.setLocation(event.getId(), point.getLat(), point.getLng());
                    event.setLocation(point);
                }
            } catch (IOException e) {
                System.err.println("Geocoding failed: " + e.getMessage());
            }
        }

        return Response.status(Response.Status.CREATED).entity(event).build();
    }

    @GET
    public Response getAllEvents() {
        return Response.ok(eventDao.findAll()).build();
    }

    @GET
    @Path("/{id}")
    public Response getEventById(@PathParam("id") String id) {
        Event event = eventDao.findById(id);
        if (event == null) return notFound("Event not found");
        return Response.ok(event).build();
    }

    @GET
    @Path("/search")
    public Response searchEvents(@QueryParam("type") String type,
                                  @QueryParam("venue") String venue,
                                  @QueryParam("keyword") String keyword,
                                  @QueryParam("fromDate") String fromDate,
                                  @QueryParam("toDate") String toDate,
                                  @QueryParam("maxCost") Double maxCost,
                                  @QueryParam("freeOnly") Boolean freeOnly,
                                  @QueryParam("availableOnly") Boolean availableOnly,
                                  @QueryParam("lat") Double lat,
                                  @QueryParam("lng") Double lng,
                                  @QueryParam("radiusKm") Double radiusKm,
                                  @QueryParam("sortBy") String sortBy,
                                  @QueryParam("sortDir") String sortDir) {
        EventSearchCriteria criteria = new EventSearchCriteria();
        criteria.setType(type);
        criteria.setVenue(venue);
        criteria.setKeyword(keyword);
        criteria.setFromDate(fromDate); // "14-Apr-2026" style, parsed in EventDao
        criteria.setToDate(toDate);
        criteria.setMaxCost(maxCost);
        criteria.setFreeOnly(freeOnly);
        criteria.setAvailableOnly(availableOnly);
        criteria.setLat(lat);
        criteria.setLng(lng);
        criteria.setRadiusKm(radiusKm);
        if (sortBy != null) criteria.setSortBy(sortBy);
        if (sortDir != null) criteria.setSortDir(sortDir);

        return Response.ok(eventDao.search(criteria)).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateEvent(@PathParam("id") String id, CreateEventRequest request) {
        Event existing = eventDao.findById(id);
        if (existing == null) return notFound("Event not found");
        if (request == null) return badRequest("Request body is required");

        if (request.getEventDate() != null && !DateTimeUtil.isValidDate(request.getEventDate())) {
            return badRequest("eventDate must be in the format dd-MMM-yyyy, e.g. 14-Apr-2026");
        }
        if (request.getEventTime() != null && !DateTimeUtil.isValidTime(request.getEventTime())) {
            return badRequest("eventTime must be in the format HH.mm, e.g. 14.00");
        }

        Document setFields = new Document();
        if (request.getTitle() != null) setFields.append("title", request.getTitle());
        if (request.getType() != null) setFields.append("type", request.getType());
        if (request.getEventDate() != null) setFields.append("eventDate", request.getEventDate());
        if (request.getEventTime() != null) setFields.append("eventTime", request.getEventTime());
        if (request.getVenue() != null) setFields.append("venue", request.getVenue());
        if (request.getCost() != null) setFields.append("cost", request.getCost());
        if (request.getMaxAttendees() != null) setFields.append("maxAttendees", request.getMaxAttendees());

        eventDao.update(id, setFields);
        return Response.ok("{\"message\":\"Event updated successfully\"}").build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteEvent(@PathParam("id") String id) {
        if (!eventDao.delete(id)) return notFound("Event not found");
        return Response.ok("{\"message\":\"Event deleted successfully\"}").build();
    }

    @POST
    @Path("/{id}/book")
    public Response bookEvent(@PathParam("id") String eventId, BookingRequest request) {
        if (request == null || request.getStudentId() == null || request.getStudentId().isBlank()) {
            return badRequest("studentId is required");
        }

        Event event = eventDao.findById(eventId);
        if (event == null) return notFound("Event not found");

        Student student = studentDao.findById(request.getStudentId());
        if (student == null) return notFound("Student not found");

        if (event.getAttendeeIds().contains(request.getStudentId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\":\"Student has already booked this event\"}")
                    .build();
        }

        boolean booked = eventDao.addAttendee(eventId, request.getStudentId());
        if (!booked) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\":\"Event is full\"}")
                    .build();
        }

        studentDao.addBookedEvent(request.getStudentId(), eventId);
        return Response.ok("{\"message\":\"Booked successfully\"}").build();
    }

    @DELETE
    @Path("/{id}/book/{studentId}")
    public Response cancelBooking(@PathParam("id") String eventId, @PathParam("studentId") String studentId) {
        Event event = eventDao.findById(eventId);
        if (event == null) return notFound("Event not found");

        eventDao.removeAttendee(eventId, studentId);
        studentDao.removeBookedEvent(studentId, eventId);
        return Response.ok("{\"message\":\"Booking cancelled\"}").build();
    }

    @GET
    @Path("/{id}/attendees")
    public Response getAttendees(@PathParam("id") String id) {
        Event event = eventDao.findById(id);
        if (event == null) return notFound("Event not found");
        return Response.ok(event.getAttendeeIds()).build();
    }

    @GET
    @Path("/external")
    public Response searchExternalEvents(@QueryParam("query") String query) {
        try {
            String raw = externalApiService.searchSkiddleEvents(query);
            return Response.ok(raw).build();
        } catch (IOException e) {
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity("{\"message\":\"Skiddle lookup failed\"}")
                    .build();
        }
    }

    private Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity("{\"message\":\"" + message + "\"}")
                .build();
    }

    private Response notFound(String message) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity("{\"message\":\"" + message + "\"}")
                .build();
    }
}