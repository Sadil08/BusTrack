package com.busapp.backend.controller;


import com.busapp.backend.entity.LostItem.ItemStatus;
import com.busapp.backend.entity.LostItem;
import com.busapp.backend.service.LostItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/lost-items")
public class LostItemController {
    @Autowired
    private LostItemService lostItemService;

    @GetMapping
    public List<LostItem> getAll() {
        return lostItemService.getAll();
    }

    @PostMapping
    public LostItem report(@RequestBody LostItem item) {
        return lostItemService.report(item);
    }

    @PutMapping("/{id}/status")
    public LostItem updateStatus(@PathVariable Long id, @RequestBody ItemStatus newStatus) {
        return lostItemService.updateStatus(id, newStatus);
    }

    @GetMapping("/passenger/{passengerId}")
    public List<LostItem> getForPassenger(@PathVariable Long passengerId) {
        return lostItemService.getForPassenger(passengerId);
    }

    @GetMapping("/bus/{busId}")
    public List<LostItem> getForBus(@PathVariable Long busId) {
        return lostItemService.getForBus(busId);
    }
}