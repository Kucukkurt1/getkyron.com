package com.example.appointment.service;

import com.example.appointment.domain.entity.*;
import com.example.appointment.domain.enums.AppointmentStatus;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.domain.enums.TimeSlotStatus;
import com.example.appointment.repository.*;
import com.example.appointment.service.exception.DoubleBookingException;
import com.example.appointment.service.exception.InvalidAppointmentException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private TimeSlotService timeSlotService;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ServiceProviderRepository serviceProviderRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @Mock
    private ServiceProviderServiceRepository serviceProviderServiceRepository;

    @InjectMocks
    private AppointmentService appointmentService;

    private Customer customer;
    private ServiceProvider serviceProvider;
    private Service service;
    private TimeSlot timeSlot;
    private ServiceProviderService serviceProviderService;
    private ProviderType providerType;

    @BeforeEach
    void setUp() {
        providerType = new ProviderType();
        providerType.setId(1L);
        providerType.setName("Doctor");

        serviceProvider = new ServiceProvider();
        serviceProvider.setId(1L);
        serviceProvider.setName("Dr. John Doe");
        serviceProvider.setEmail("john.doe@example.com");
        serviceProvider.setStatus(ProviderStatus.ACTIVE);
        serviceProvider.setProviderType(providerType);

        customer = new Customer();
        customer.setId(1L);
        customer.setName("Jane Smith");
        customer.setEmail("jane.smith@example.com");

        service = new Service();
        service.setId(1L);
        service.setName("Consultation");
        service.setDurationMinutes(30);
        service.setBasePrice(new BigDecimal("100.00"));

        timeSlot = new TimeSlot();
        timeSlot.setId(1L);
        timeSlot.setServiceProvider(serviceProvider);
        timeSlot.setStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        timeSlot.setEndTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(30));
        timeSlot.setStatus(TimeSlotStatus.AVAILABLE);

        serviceProviderService = new ServiceProviderService();
        serviceProviderService.setId(1L);
        serviceProviderService.setServiceProvider(serviceProvider);
        serviceProviderService.setService(service);
        serviceProviderService.setIsAvailable(true);
        serviceProviderService.setPrice(new BigDecimal("100.00"));
    }

    @Test
    void createAppointment_Success() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;
        String notes = "Test appointment";

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));
        when(appointmentRepository.findAll()).thenReturn(new ArrayList<>());
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> {
            Appointment appointment = invocation.getArgument(0);
            appointment.setId(1L);
            return appointment;
        });

        // When
        Appointment result = appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, notes
        );

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getCustomer()).isEqualTo(customer);
        assertThat(result.getServiceProvider()).isEqualTo(serviceProvider);
        assertThat(result.getService()).isEqualTo(service);
        assertThat(result.getTimeSlot()).isEqualTo(timeSlot);
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.SCHEDULED);
        assertThat(result.getNotes()).isEqualTo(notes);

        verify(timeSlotService).validateAvailability(timeSlot);
        verify(timeSlotService).markAsBooked(timeSlot);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void createAppointment_ThrowsDoubleBookingException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;
        String notes = "Test appointment";

        timeSlot.setStatus(TimeSlotStatus.BOOKED);

        Appointment existingAppointment = new Appointment();
        existingAppointment.setId(2L);
        existingAppointment.setCustomer(customer);
        existingAppointment.setServiceProvider(serviceProvider);
        existingAppointment.setService(service);
        existingAppointment.setTimeSlot(timeSlot);
        existingAppointment.setAppointmentDateTime(timeSlot.getStartTime());
        existingAppointment.setStatus(AppointmentStatus.SCHEDULED);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        // Allow validateAvailability to pass (mock it to do nothing)
        lenient().doNothing().when(timeSlotService).validateAvailability(timeSlot);
        when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));
        // Mock to return existing appointment when checking for time slot conflicts
        when(appointmentRepository.findAll()).thenReturn(List.of(existingAppointment));

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, notes
        ))
                .isInstanceOf(DoubleBookingException.class)
                .hasMessageContaining("Cannot create appointment. Provider already has an appointment during the requested time slot.");

        verify(timeSlotService).validateAvailability(timeSlot);
        verify(appointmentRepository, never()).save(any(Appointment.class));
        verify(timeSlotService, never()).markAsBooked(timeSlot);
    }

    @Test
    void cancelAppointment_Success() {
        // Given
        Long appointmentId = 1L;
        String cancellationReason = "Customer requested cancellation";

        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setCustomer(customer);
        appointment.setServiceProvider(serviceProvider);
        appointment.setService(service);
        appointment.setTimeSlot(timeSlot);
        appointment.setAppointmentDateTime(timeSlot.getStartTime());
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Appointment result = appointmentService.cancelAppointment(appointmentId, cancellationReason);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
        assertThat(result.getCancellationReason()).isEqualTo(cancellationReason);

        verify(timeSlotService).markAsAvailable(timeSlot);
        verify(appointmentRepository).save(appointment);
    }

    @Test
    void updateStatus_Success() {
        // Given
        Long appointmentId = 1L;
        AppointmentStatus newStatus = AppointmentStatus.CONFIRMED;

        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setCustomer(customer);
        appointment.setServiceProvider(serviceProvider);
        appointment.setService(service);
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(1));
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Appointment result = appointmentService.updateStatus(appointmentId, newStatus);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(newStatus);

        verify(appointmentRepository).findById(appointmentId);
        verify(appointmentRepository).save(appointment);
    }

    // Entity not found tests
    @Test
    void createAppointment_CustomerNotFound_ThrowsIllegalArgumentException() {
        // Given
        Long customerId = 999L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Customer not found with id: " + customerId);
    }

    @Test
    void createAppointment_ServiceProviderNotFound_ThrowsIllegalArgumentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 999L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Service provider not found with id: " + serviceProviderId);
    }

    @Test
    void createAppointment_ServiceNotFound_ThrowsIllegalArgumentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 999L;
        Long timeSlotId = 1L;

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Service not found with id: " + serviceId);
    }

    @Test
    void findById_AppointmentNotFound_ThrowsIllegalArgumentException() {
        // Given
        Long appointmentId = 999L;
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> appointmentService.findById(appointmentId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Appointment not found with id: " + appointmentId);
    }

    @Test
    void cancelAppointment_AppointmentNotFound_ThrowsIllegalArgumentException() {
        // Given
        Long appointmentId = 999L;
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> appointmentService.cancelAppointment(appointmentId, "reason"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Appointment not found with id: " + appointmentId);
    }

    @Test
    void updateStatus_AppointmentNotFound_ThrowsIllegalArgumentException() {
        // Given
        Long appointmentId = 999L;
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> appointmentService.updateStatus(appointmentId, AppointmentStatus.CONFIRMED))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Appointment not found with id: " + appointmentId);
    }

    // InvalidAppointmentException tests
    @Test
    void createAppointment_ProviderNotActive_ThrowsInvalidAppointmentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        serviceProvider.setStatus(ProviderStatus.INACTIVE);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        lenient().doNothing().when(timeSlotService).validateAvailability(timeSlot);

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Service provider is not active");
    }

    @Test
    void createAppointment_ServiceNotOfferedByProvider_ThrowsInvalidAppointmentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        lenient().doNothing().when(timeSlotService).validateAvailability(timeSlot);
        when(serviceProviderServiceRepository.findAll()).thenReturn(new ArrayList<>());

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Service with id " + serviceId + " is not offered by provider with id " + serviceProviderId);
    }

    @Test
    void createAppointment_ServiceNotAvailable_ThrowsInvalidAppointmentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        serviceProviderService.setIsAvailable(false);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        lenient().doNothing().when(timeSlotService).validateAvailability(timeSlot);
        when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Service with id " + serviceId + " is not available from provider with id " + serviceProviderId);
    }

    @Test
    void createAppointment_TimeSlotBelongsToDifferentProvider_ThrowsInvalidAppointmentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        ServiceProvider differentProvider = new ServiceProvider();
        differentProvider.setId(2L);
        differentProvider.setStatus(ProviderStatus.ACTIVE);
        timeSlot.setServiceProvider(differentProvider);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        lenient().doNothing().when(timeSlotService).validateAvailability(timeSlot);
        when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Time slot does not belong to the specified service provider");
    }

    @Test
    void createAppointment_ServiceDurationExceedsTimeSlot_ThrowsInvalidAppointmentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        // Service duration is 30 minutes, but time slot is only 15 minutes
        service.setDurationMinutes(30);
        timeSlot.setStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0));
        timeSlot.setEndTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(15));

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        lenient().doNothing().when(timeSlotService).validateAvailability(timeSlot);
        when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Service duration exceeds available time slot duration");
    }

    @Test
    void createAppointmentWithoutTimeSlot_ProviderNotActive_ThrowsInvalidAppointmentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        LocalDateTime appointmentDateTime = LocalDateTime.now().plusDays(1);

        serviceProvider.setStatus(ProviderStatus.INACTIVE);

        lenient().when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        lenient().when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        lenient().when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        lenient().when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));
        lenient().when(appointmentRepository.findAll()).thenReturn(new ArrayList<>());

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointmentWithoutTimeSlot(
                customerId, serviceProviderId, serviceId, appointmentDateTime, "notes"
        ))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Service provider is not active");
    }

    @Test
    void createAppointmentWithoutTimeSlot_ServiceNotOffered_ThrowsInvalidAppointmentException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        LocalDateTime appointmentDateTime = LocalDateTime.now().plusDays(1);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(serviceProviderServiceRepository.findAll()).thenReturn(new ArrayList<>());

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointmentWithoutTimeSlot(
                customerId, serviceProviderId, serviceId, appointmentDateTime, "notes"
        ))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Service with id " + serviceId + " is not offered by provider with id " + serviceProviderId);
    }

    @Test
    void createAppointmentWithoutTimeSlot_DoubleBooking_ThrowsDoubleBookingException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        LocalDateTime appointmentDateTime = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0);
        service.setDurationMinutes(30);

        Appointment conflictingAppointment = new Appointment();
        conflictingAppointment.setId(2L);
        conflictingAppointment.setServiceProvider(serviceProvider); // Ensure ServiceProvider is set
        conflictingAppointment.setService(service);
        conflictingAppointment.setAppointmentDateTime(appointmentDateTime);
        conflictingAppointment.setStatus(AppointmentStatus.SCHEDULED);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));
        when(appointmentRepository.findAll()).thenReturn(List.of(conflictingAppointment));

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointmentWithoutTimeSlot(
                customerId, serviceProviderId, serviceId, appointmentDateTime, "notes"
        ))
                .isInstanceOf(DoubleBookingException.class)
                .hasMessageContaining("Cannot create appointment. Provider already has an appointment during the requested time slot.");
    }

    // Cancel appointment edge cases
    @Test
    void cancelAppointment_AlreadyCancelled_ThrowsInvalidAppointmentException() {
        // Given
        Long appointmentId = 1L;
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason("Already cancelled");

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        // When/Then
        assertThatThrownBy(() -> appointmentService.cancelAppointment(appointmentId, "New reason"))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Appointment is already cancelled");
    }

    @Test
    void cancelAppointment_CompletedAppointment_ThrowsInvalidAppointmentException() {
        // Given
        Long appointmentId = 1L;
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setStatus(AppointmentStatus.COMPLETED);

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        // When/Then
        assertThatThrownBy(() -> appointmentService.cancelAppointment(appointmentId, "reason"))
                .isInstanceOf(InvalidAppointmentException.class)
                .hasMessageContaining("Cannot cancel a completed appointment");
    }

    @Test
    void cancelAppointment_WithoutTimeSlot_Success() {
        // Given
        Long appointmentId = 1L;
        String cancellationReason = "Customer requested cancellation";

        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setCustomer(customer);
        appointment.setServiceProvider(serviceProvider);
        appointment.setService(service);
        appointment.setTimeSlot(null); // No time slot
        appointment.setAppointmentDateTime(LocalDateTime.now().plusDays(1));
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Appointment result = appointmentService.cancelAppointment(appointmentId, cancellationReason);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
        assertThat(result.getCancellationReason()).isEqualTo(cancellationReason);

        verify(timeSlotService, never()).markAsAvailable(any());
        verify(appointmentRepository).save(appointment);
    }

    // Additional status transition tests
    @Test
    void updateStatus_ToCancelled_Success() {
        // Given
        Long appointmentId = 1L;
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Appointment result = appointmentService.updateStatus(appointmentId, AppointmentStatus.CANCELLED);

        // Then
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    void updateStatus_ToCompleted_Success() {
        // Given
        Long appointmentId = 1L;
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setStatus(AppointmentStatus.CONFIRMED);

        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Appointment result = appointmentService.updateStatus(appointmentId, AppointmentStatus.COMPLETED);

        // Then
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.COMPLETED);
    }

    @Test
    void createAppointment_TimeSlotAlreadyBooked_ThrowsDoubleBookingException() {
        // Given
        Long customerId = 1L;
        Long serviceProviderId = 1L;
        Long serviceId = 1L;
        Long timeSlotId = 1L;

        Appointment existingAppointment = new Appointment();
        existingAppointment.setId(2L);
        existingAppointment.setServiceProvider(serviceProvider); // Ensure ServiceProvider is set to prevent NPE
        existingAppointment.setService(service); // Also set service to prevent NPE
        existingAppointment.setTimeSlot(timeSlot);
        existingAppointment.setAppointmentDateTime(timeSlot.getStartTime());
        existingAppointment.setStatus(AppointmentStatus.SCHEDULED);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(serviceProviderRepository.findById(serviceProviderId)).thenReturn(Optional.of(serviceProvider));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(timeSlotService.findById(timeSlotId)).thenReturn(timeSlot);
        lenient().doNothing().when(timeSlotService).validateAvailability(timeSlot);
        when(serviceProviderServiceRepository.findAll()).thenReturn(List.of(serviceProviderService));
        when(appointmentRepository.findAll()).thenReturn(List.of(existingAppointment));

        // When/Then
        assertThatThrownBy(() -> appointmentService.createAppointment(
                customerId, serviceProviderId, serviceId, timeSlotId, "notes"
        ))
                .isInstanceOf(DoubleBookingException.class)
                .hasMessageContaining("Cannot create appointment. Provider already has an appointment during the requested time slot.");
    }
}

