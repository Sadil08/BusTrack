package com.busapp.backend.controller;

import com.busapp.backend.entity.Bus;
import com.busapp.backend.service.BusService;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/buses")
public class BusController {
    @Autowired
    private BusService busService;

    @GetMapping
    public List<Bus> getAll() {
        return busService.getAll();
    }

    @PostMapping
    public Bus create(@RequestBody Bus bus) {
        return busService.create(bus);
    }

    @PutMapping("/{id}/location")
    public Bus updateLocation(@PathVariable Long id, @RequestBody Point newLocation) {
        return busService.updateLocation(id, newLocation);
    }
}