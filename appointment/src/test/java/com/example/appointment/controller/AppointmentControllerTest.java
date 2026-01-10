package com.example.appointment.controller;

import com.example.appointment.domain.entity.Appointment;
import com.example.appointment.domain.entity.Customer;
import com.example.appointment.domain.entity.ProviderType;
import com.example.appointment.domain.entity.Service;
import com.example.appointment.domain.entity.ServiceProvider;
import com.example.appointment.domain.entity.TimeSlot;
import com.example.appointment.domain.enums.AppointmentStatus;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.domain.enums.TimeSlotStatus;
import com.example.appointment.service.AppointmentService;
import com.example.appointment.service.exception.DoubleBookingException;
import com.example.appointment.service.exception.InvalidAppointmentException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppointmentController.class)
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentService appointmentService;

    @Test
    void createAppointment_Returns201Created() throws Exception {
        // Given
        String requestJson = """
                {
                    "customerId": 1,
                    "serviceProviderId": 1,
                    "serviceId": 1,
                    "timeSlotId": 1,
                    "notes": "Test appointment notes"
                }
                """;

        Appointment savedAppointment = createTestAppointment();
        savedAppointment.setId(1L);

        when(appointmentService.createAppointment(1L, 1L, 1L, 1L, "Test appointment notes"))
                .thenReturn(savedAppointment);

        // When & Then
        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andExpect(jsonPath("$.notes").value("Test appointment notes"));
    }

    @Test
    void getAppointment_Returns200Ok() throws Exception {
        // Given
        Long appointmentId = 1L;
        Appointment appointment = createTestAppointment();
        appointment.setId(appointmentId);
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        when(appointmentService.findById(appointmentId)).thenReturn(appointment);

        // When & Then
        mockMvc.perform(get("/appointments/{id}", appointmentId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(appointmentId))
                .andExpect(jsonPath("$.status").value("SCHEDULED"))
                .andExpect(jsonPath("$.customer").exists())
                .andExpect(jsonPath("$.serviceProvider").exists())
                .andExpect(jsonPath("$.service").exists());
    }

    @Test
    void createAppointment_WithMissingCustomerId_Returns400BadRequest() throws Exception {
        // Given - Create request JSON without customerId
        String invalidJson = """
                {
                    "serviceProviderId": 1,
                    "serviceId": 1,
                    "timeSlotId": 1,
                    "notes": "Test notes"
                }
                """;

        // When & Then
        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAppointment_NotFound_Returns404() throws Exception {
        // Given
        Long appointmentId = 999L;
        when(appointmentService.findById(appointmentId))
                .thenThrow(new IllegalArgumentException("Appointment not found with id: " + appointmentId));

        // When & Then
        mockMvc.perform(get("/appointments/{id}", appointmentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Appointment not found with id: " + appointmentId));
    }

    @Test
    void cancelAppointment_NotFound_Returns404() throws Exception {
        // Given
        Long appointmentId = 999L;
        when(appointmentService.cancelAppointment(appointmentId, null))
                .thenThrow(new IllegalArgumentException("Appointment not found with id: " + appointmentId));

        // When & Then
        mockMvc.perform(delete("/appointments/{id}", appointmentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Appointment not found with id: " + appointmentId));
    }

    @Test
    void cancelAppointment_AlreadyCancelled_Returns400() throws Exception {
        // Given
        Long appointmentId = 1L;
        when(appointmentService.cancelAppointment(appointmentId, "reason"))
                .thenThrow(new InvalidAppointmentException("Appointment is already cancelled"));

        String requestBody = """
                {
                    "reason": "reason"
                }
                """;

        // When & Then
        mockMvc.perform(delete("/appointments/{id}", appointmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Appointment is already cancelled"));
    }

    @Test
    void cancelAppointment_CompletedAppointment_Returns400() throws Exception {
        // Given
        Long appointmentId = 1L;
        when(appointmentService.cancelAppointment(appointmentId, "reason"))
                .thenThrow(new InvalidAppointmentException("Cannot cancel a completed appointment"));

        String requestBody = """
                {
                    "reason": "reason"
                }
                """;

        // When & Then
        mockMvc.perform(delete("/appointments/{id}", appointmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Cannot cancel a completed appointment"));
    }

    @Test
    void createAppointment_InvalidAppointmentException_Returns400() throws Exception {
        // Given
        String requestJson = """
                {
                    "customerId": 1,
                    "serviceProviderId": 1,
                    "serviceId": 1,
                    "timeSlotId": 1,
                    "notes": "Test appointment notes"
                }
                """;

        when(appointmentService.createAppointment(1L, 1L, 1L, 1L, "Test appointment notes"))
                .thenThrow(new InvalidAppointmentException("Service provider is not active"));

        // When & Then
        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Service provider is not active"));
    }

    @Test
    void createAppointment_DoubleBookingException_Returns400() throws Exception {
        // Given
        String requestJson = """
                {
                    "customerId": 1,
                    "serviceProviderId": 1,
                    "serviceId": 1,
                    "timeSlotId": 1,
                    "notes": "Test appointment notes"
                }
                """;

        when(appointmentService.createAppointment(1L, 1L, 1L, 1L, "Test appointment notes"))
                .thenThrow(new DoubleBookingException("Time slot is already booked"));

        // When & Then
        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Time slot is already booked"));
    }

    @Test
    void createAppointmentWithoutTimeSlot_InvalidRequest_Returns400() throws Exception {
        // Given - Missing required fields
        String invalidJson = """
                {
                    "customerId": 1,
                    "serviceProviderId": 1
                }
                """;

        // When & Then
        mockMvc.perform(post("/appointments/without-timeslot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createAppointmentWithoutTimeSlot_InvalidAppointmentException_Returns400() throws Exception {
        // Given
        String requestJson = """
                {
                    "customerId": 1,
                    "serviceProviderId": 1,
                    "serviceId": 1,
                    "appointmentDateTime": "2024-12-31T10:00:00",
                    "notes": "Test notes"
                }
                """;

        LocalDateTime appointmentDateTime = LocalDateTime.of(2024, 12, 31, 10, 0);
        when(appointmentService.createAppointmentWithoutTimeSlot(1L, 1L, 1L, appointmentDateTime, "Test notes"))
                .thenThrow(new InvalidAppointmentException("Service provider is not active"));

        // When & Then
        mockMvc.perform(post("/appointments/without-timeslot")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Service provider is not active"));
    }

    @Test
    void getAppointmentsByProvider_EmptyList_Returns200() throws Exception {
        // Given
        Long providerId = 1L;
        when(appointmentService.findByServiceProvider(providerId)).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/appointments/provider/{providerId}", providerId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getAppointmentsByCustomer_EmptyList_Returns200() throws Exception {
        // Given
        Long customerId = 1L;
        when(appointmentService.findByCustomer(customerId)).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/appointments/customer/{customerId}", customerId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void createAppointment_WithNullValues_Returns400() throws Exception {
        // Given - Request with null values
        String invalidJson = """
                {
                    "customerId": null,
                    "serviceProviderId": 1,
                    "serviceId": 1,
                    "timeSlotId": 1
                }
                """;

        // When & Then
        mockMvc.perform(post("/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelAppointment_WithoutBody_Success() throws Exception {
        // Given
        Long appointmentId = 1L;
        Appointment appointment = createTestAppointment();
        appointment.setId(appointmentId);
        appointment.setStatus(AppointmentStatus.CANCELLED);

        when(appointmentService.cancelAppointment(appointmentId, null)).thenReturn(appointment);

        // When & Then
        mockMvc.perform(delete("/appointments/{id}", appointmentId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(appointmentId))
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    private Appointment createTestAppointment() {
        ProviderType providerType = new ProviderType();
        providerType.setId(1L);
        providerType.setName("Doctor");

        ServiceProvider serviceProvider = new ServiceProvider();
        serviceProvider.setId(1L);
        serviceProvider.setName("Dr. John Doe");
        serviceProvider.setEmail("john.doe@example.com");
        serviceProvider.setStatus(ProviderStatus.ACTIVE);
        serviceProvider.setProviderType(providerType);

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Jane Smith");
        customer.setEmail("jane.smith@example.com");

        Service service = new Service();
        service.setId(1L);
        service.setName("Consultation");
        service.setDurationMinutes(30);
        service.setBasePrice(new BigDecimal("100.00"));

        TimeSlot timeSlot = new TimeSlot();
        timeSlot.setId(1L);
        timeSlot.setServiceProvider(serviceProvider);
        timeSlot.setStartTime(LocalDateTime.now().plusDays(1));
        timeSlot.setEndTime(LocalDateTime.now().plusDays(1).plusMinutes(30));
        timeSlot.setStatus(TimeSlotStatus.BOOKED);

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setServiceProvider(serviceProvider);
        appointment.setService(service);
        appointment.setTimeSlot(timeSlot);
        appointment.setAppointmentDateTime(timeSlot.getStartTime());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setNotes("Test appointment notes");

        return appointment;
    }
}
