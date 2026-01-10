package com.example.appointment.controller;

import com.example.appointment.domain.entity.TimeSlot;
import com.example.appointment.service.TimeSlotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/time-slots")
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    public TimeSlotController(TimeSlotService timeSlotService) {
        this.timeSlotService = timeSlotService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimeSlot> getTimeSlot(@PathVariable Long id) {
        TimeSlot timeSlot = timeSlotService.findById(id);
        return ResponseEntity.ok(timeSlot);
    }

    @GetMapping("/available")
    public ResponseEntity<List<TimeSlot>> getAvailableTimeSlots(
            @RequestParam Long providerId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        List<TimeSlot> timeSlots = timeSlotService.findAvailableTimeSlotsByProviderId(providerId, startTime, endTime);
        return ResponseEntity.ok(timeSlots);
    }

    @PatchMapping("/{id}/block")
    public ResponseEntity<TimeSlot> blockTimeSlot(@PathVariable Long id) {
        TimeSlot timeSlot = timeSlotService.findById(id);
        timeSlotService.markAsBlocked(timeSlot);
        return ResponseEntity.ok(timeSlot);
    }

    @PatchMapping("/{id}/available")
    public ResponseEntity<TimeSlot> markTimeSlotAvailable(@PathVariable Long id) {
        TimeSlot timeSlot = timeSlotService.findById(id);
        timeSlotService.markAsAvailable(timeSlot);
        return ResponseEntity.ok(timeSlot);
    }
}

