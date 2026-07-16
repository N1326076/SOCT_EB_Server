package com.campus.rajni.resource;

import com.campus.rajni.dao.EventDao;
import com.campus.rajni.dao.StudentDao;
import com.campus.rajni.dto.LoginRequest;
import com.campus.rajni.dto.RegisterRequest;
import com.campus.rajni.model.Student;
import org.mindrot.jbcrypt.BCrypt;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/students")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class StudentResource {

    private final StudentDao studentDao = new StudentDao();
    private final EventDao eventDao = new EventDao();

    @POST
    @Path("/register")
    public Response register(RegisterRequest request) {

        if (request == null
                || request.getFullName() == null || request.getFullName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()
                || request.getStudentNumber() == null || request.getStudentNumber().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"message\":\"fullName, email, password and studentNumber are required\"}")
                    .build();
        }

        if (!request.getEmail().contains("@")) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"message\":\"email must be a valid address\"}")
                    .build();
        }

        if (studentDao.existsByEmail(request.getEmail())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"message\":\"Email already registered\"}")
                    .build();
        }

        Student student = new Student();
        student.setFullName(request.getFullName());
        student.setEmail(request.getEmail());
        student.setPasswordHash(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
        student.setStudentNumber(request.getStudentNumber());

        studentDao.insert(student);
        student.setPasswordHash(null);

        return Response.status(Response.Status.CREATED).entity(student).build();
    }

    @POST
    @Path("/login")
    public Response login(LoginRequest request) {

        if (request == null
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"message\":\"email and password are required\"}")
                    .build();
        }

        Student student = studentDao.findByEmail(request.getEmail());
        if (student == null || !BCrypt.checkpw(request.getPassword(), student.getPasswordHash())) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("{\"message\":\"Invalid email or password\"}")
                    .build();
        }

        return Response.ok("{\"message\":\"Login successful\",\"studentId\":\"" + student.getId() + "\"}").build();
    }

    @GET
    @Path("/{id}")
    public Response getProfile(@PathParam("id") String id) {
        Student student = studentDao.findById(id);
        if (student == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"message\":\"Student not found\"}")
                    .build();
        }
        student.setPasswordHash(null);
        return Response.ok(student).build();
    }

    // Purple-only feature: bookmarking/favourites
    @POST
    @Path("/{id}/favourites/{eventId}")
    public Response addFavourite(@PathParam("id") String id, @PathParam("eventId") String eventId) {
        if (studentDao.findById(id) == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"message\":\"Student not found\"}")
                    .build();
        }
        if (eventDao.findById(eventId) == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"message\":\"Event not found\"}")
                    .build();
        }

        boolean added = studentDao.addFavourite(id, eventId);
        if (added) {
            eventDao.incrementFavouriteCount(eventId, 1);
        }
        return Response.ok("{\"message\":\"" + (added ? "Added to favourites" : "Already favourited") + "\"}").build();
    }

    @DELETE
    @Path("/{id}/favourites/{eventId}")
    public Response removeFavourite(@PathParam("id") String id, @PathParam("eventId") String eventId) {
        boolean removed = studentDao.removeFavourite(id, eventId);
        if (removed) {
            eventDao.incrementFavouriteCount(eventId, -1);
        }
        return Response.ok("{\"message\":\"Removed from favourites\"}").build();
    }
    
    @GET
    @Path("/ping")
    public Response ping() {
        return Response.ok("{\"message\":\"Student resource is alive\"}").build();
    }
}