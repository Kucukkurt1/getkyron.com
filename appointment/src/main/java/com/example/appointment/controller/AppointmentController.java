package com.example.appointment.controller;

import com.example.appointment.domain.entity.Appointment;
import com.example.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<Appointment> createAppointment(@Valid @RequestBody CreateAppointmentRequest request) {
        Appointment appointment = appointmentService.createAppointment(
                request.customerId(),
                request.serviceProviderId(),
                request.serviceId(),
                request.timeSlotId(),
                request.notes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }

    @PostMapping("/without-timeslot")
    public ResponseEntity<Appointment> createAppointmentWithoutTimeSlot(@Valid @RequestBody CreateAppointmentWithoutTimeSlotRequest request) {
        Appointment appointment = appointmentService.createAppointmentWithoutTimeSlot(
                request.customerId(),
                request.serviceProviderId(),
                request.serviceId(),
                request.appointmentDateTime(),
                request.notes()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointment(@PathVariable Long id) {
        Appointment appointment = appointmentService.findById(id);
        return ResponseEntity.ok(appointment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Appointment> cancelAppointment(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        Appointment appointment = appointmentService.cancelAppointment(id, reason);
        return ResponseEntity.ok(appointment);
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByProvider(@PathVariable Long providerId) {
        List<Appointment> appointments = appointmentService.findByServiceProvider(providerId);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByCustomer(@PathVariable Long customerId) {
        List<Appointment> appointments = appointmentService.findByCustomer(customerId);
        return ResponseEntity.ok(appointments);
    }

    public record CreateAppointmentRequest(
            @NotNull Long customerId,
            Long serviceProviderId,
            Long serviceId,
            Long timeSlotId,
            String notes
    ) {}

    public record CreateAppointmentWithoutTimeSlotRequest(
            @NotNull Long customerId,
            @NotNull Long serviceProviderId,
            @NotNull Long serviceId,
            @NotNull LocalDateTime appointmentDateTime,
            String notes
    ) {}
}









