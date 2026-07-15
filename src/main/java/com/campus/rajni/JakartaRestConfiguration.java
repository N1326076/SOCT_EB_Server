package com.campus.rajni;

import com.campus.rajni.config.ObjectMapperProvider;
import com.campus.rajni.filter.AuthFilter;
import com.campus.rajni.filter.CorsFilter;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import javax.ws.rs.ApplicationPath;

@ApplicationPath("/api")
public class JakartaRestConfiguration extends ResourceConfig {

    public JakartaRestConfiguration() {
        packages("com.campus.rajni.resource");
        register(JacksonFeature.class);
        register(ObjectMapperProvider.class);
        register(CorsFilter.class);
        register(AuthFilter.class);
    }
}
