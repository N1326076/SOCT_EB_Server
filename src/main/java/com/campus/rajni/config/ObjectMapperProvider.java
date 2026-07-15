package com.campus.rajni.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import javax.ws.rs.ext.ContextResolver;
import javax.ws.rs.ext.Provider;

// Tells Jersey which ObjectMapper to use for all JSON (de)serialization.
// Without this, Jackson has no idea how to handle java.time types
@Provider
public class ObjectMapperProvider implements ContextResolver<ObjectMapper> {

    // Built once and reused for every request (ObjectMapper is thread-safe
    private final ObjectMapper mapper = new ObjectMapper()
            // Adds support for java.time classes (Instant, LocalDateTime, etc.)
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // Jersey calls this for every request/response body that needs
    @Override
    public ObjectMapper getContext(Class<?> type) {
        return mapper;
    }
}