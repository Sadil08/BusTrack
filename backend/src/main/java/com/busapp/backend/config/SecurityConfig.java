package com.busapp.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.busapp.backend.security.JwtFilter;
import org.springframework.http.HttpMethod;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Autowired
    private JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // For hashing
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // Disable CSRF for API
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // JWT stateless
            .authorizeHttpRequests(auth -> auth
                // Open endpoints (no auth)
                .requestMatchers("/auth/**", "/users/register", "/users").permitAll()  // Login/register

                // Roles (admin only)
                .requestMatchers("/roles/**").hasRole("ADMIN")

                // Routes (admin manage, all read)
                .requestMatchers(HttpMethod.GET, "/routes/**").permitAll()  // Anyone views routes
                .requestMatchers("/routes/**").hasRole("ADMIN")  // Create/update/delete for admin

                // Buses (admin manage, authenticated read)
                .requestMatchers(HttpMethod.GET, "/buses/**").authenticated()  // View buses (passengers/drivers)
                .requestMatchers("/buses/**").hasRole("ADMIN")  // Manage buses

                // Locations (drivers update, authenticated read)
                .requestMatchers(HttpMethod.POST, "/locations/**").hasRole("DRIVER")  // Drivers send updates
                .requestMatchers(HttpMethod.PUT, "/locations/**").hasRole("DRIVER")
                .requestMatchers("/locations/**").authenticated()  // Read for passengers

                // Trips (passengers manage own, admin view all)
                .requestMatchers("/trips/**").authenticated()  // General auth for trips
                // Fine-tune if needed, e.g., @PreAuthorize in controller for own trips

                // Lost Items (passengers report/view own, drivers/admins view/update for bus)
                .requestMatchers(HttpMethod.POST, "/lost-items/**").authenticated()  // Report (passengers)
                .requestMatchers(HttpMethod.GET, "/lost-items/passenger/**").authenticated()  // View own
                .requestMatchers("/lost-items/**").hasAnyRole("DRIVER", "ADMIN")  // Update/view bus-specific

                // All other require auth
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);  // JWT filter

        return http.build();
    }
}