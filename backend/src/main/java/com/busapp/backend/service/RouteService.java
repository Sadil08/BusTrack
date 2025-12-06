package com.busapp.backend.service;

import com.busapp.backend.entity.Route;
import com.busapp.backend.repository.RouteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@Service
public class RouteService {
    @Autowired
    private RouteRepository routeRepository;

    public List<Route> getAll() {
        return routeRepository.findAll();
    }

    public Route create(Route route) {
        return routeRepository.save(route);
    }

    // Add more, e.g., findByStartAndEnd for searches
}