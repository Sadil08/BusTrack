package com.busapp.backend.controller;

import com.busapp.backend.entity.Route;
import com.busapp.backend.service.RouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/routes")
public class RouteController {
    @Autowired
    private RouteService routeService;

    @GetMapping
    public List<Route> getAll() {
        return routeService.getAll();
    }

    @PostMapping
    public Route create(@RequestBody Route route) {
        return routeService.create(route);
    }
}