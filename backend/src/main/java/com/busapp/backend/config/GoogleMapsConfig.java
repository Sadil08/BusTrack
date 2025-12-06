package com.busapp.backend.config;

import com.google.maps.GeoApiContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GoogleMapsConfig {

    @Value("${google.maps.api.key}")
    private String apiKey;

    @Value("${google.maps.api.enabled:true}")
    private boolean enabled;

    @Bean
    public GeoApiContext geoApiContext() {
        if (!enabled) {
            return null;
        }

        return new GeoApiContext.Builder()
                .apiKey(apiKey)
                .build();
    }

    public boolean isEnabled() {
        return enabled && apiKey != null && !apiKey.isEmpty() && !apiKey.equals("YOUR_GOOGLE_MAPS_API_KEY_HERE");
    }
}
