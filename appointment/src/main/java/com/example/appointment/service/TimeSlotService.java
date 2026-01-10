package com.example.appointment.service;

import com.example.appointment.domain.entity.ServiceProvider;
import com.example.appointment.domain.entity.TimeSlot;
import com.example.appointment.domain.enums.TimeSlotStatus;
import com.example.appointment.repository.TimeSlotRepository;
import com.example.appointment.service.exception.TimeSlotNotAvailableException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;

    public TimeSlotService(TimeSlotRepository timeSlotRepository) {
        this.timeSlotRepository = timeSlotRepository;
    }

    public TimeSlot findById(Long id) {
        return timeSlotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Time slot not found with id: " + id));
    }

    public List<TimeSlot> findAvailableTimeSlots(ServiceProvider serviceProvider, LocalDateTime startTime, LocalDateTime endTime) {
        return timeSlotRepository.findAll().stream()
                .filter(ts -> ts.getServiceProvider().getId().equals(serviceProvider.getId()))
                .filter(ts -> ts.getStatus() == TimeSlotStatus.AVAILABLE)
                .filter(ts -> !ts.getStartTime().isBefore(startTime) && !ts.getEndTime().isAfter(endTime))
                .toList();
    }

    public List<TimeSlot> findAvailableTimeSlotsByProviderId(Long providerId, LocalDateTime startTime, LocalDateTime endTime) {
        return timeSlotRepository.findAll().stream()
                .filter(ts -> ts.getServiceProvider().getId().equals(providerId))
                .filter(ts -> ts.getStatus() == TimeSlotStatus.AVAILABLE)
                .filter(ts -> !ts.getStartTime().isBefore(startTime) && !ts.getEndTime().isAfter(endTime))
                .toList();
    }

    public void validateAvailability(TimeSlot timeSlot) {
        if (timeSlot.getStatus() != TimeSlotStatus.AVAILABLE) {
            throw new TimeSlotNotAvailableException(
                    "Time slot with id " + timeSlot.getId() + " is not available. Current status: " + timeSlot.getStatus()
            );
        }
    }

    public void markAsBooked(TimeSlot timeSlot) {
        validateAvailability(timeSlot);
        timeSlot.setStatus(TimeSlotStatus.BOOKED);
        timeSlotRepository.save(timeSlot);
    }

    public void markAsAvailable(TimeSlot timeSlot) {
        timeSlot.setStatus(TimeSlotStatus.AVAILABLE);
        timeSlotRepository.save(timeSlot);
    }

    public void markAsBlocked(TimeSlot timeSlot) {
        timeSlot.setStatus(TimeSlotStatus.BLOCKED);
        timeSlotRepository.save(timeSlot);
    }

    public boolean isAvailable(TimeSlot timeSlot) {
        return timeSlot.getStatus() == TimeSlotStatus.AVAILABLE;
    }
}

