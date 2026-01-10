package com.example.appointment.service;

import com.example.appointment.domain.entity.Appointment;
import com.example.appointment.domain.entity.Customer;
import com.example.appointment.domain.entity.Service;
import com.example.appointment.domain.entity.ServiceProvider;
import com.example.appointment.domain.entity.ServiceProviderService;
import com.example.appointment.domain.entity.TimeSlot;
import com.example.appointment.domain.enums.AppointmentStatus;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.repository.AppointmentRepository;
import com.example.appointment.repository.CustomerRepository;
import com.example.appointment.repository.ServiceProviderRepository;
import com.example.appointment.repository.ServiceProviderServiceRepository;
import com.example.appointment.repository.ServiceRepository;
import com.example.appointment.service.exception.DoubleBookingException;
import com.example.appointment.service.exception.InvalidAppointmentException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Service
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotService timeSlotService;
    private final CustomerRepository customerRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceProviderServiceRepository serviceProviderServiceRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            TimeSlotService timeSlotService,
            CustomerRepository customerRepository,
            ServiceProviderRepository serviceProviderRepository,
            ServiceRepository serviceRepository,
            ServiceProviderServiceRepository serviceProviderServiceRepository) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotService = timeSlotService;
        this.customerRepository = customerRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.serviceRepository = serviceRepository;
        this.serviceProviderServiceRepository = serviceProviderServiceRepository;
    }

    public Appointment createAppointment(Long customerId, Long serviceProviderId, Long serviceId, Long timeSlotId, String notes) {
        Customer customer = findCustomer(customerId);
        ServiceProvider serviceProvider = findServiceProvider(serviceProviderId);
        Service service = findService(serviceId);
        TimeSlot timeSlot = timeSlotService.findById(timeSlotId);

        validateAppointmentCreation(customer, serviceProvider, service, timeSlot);
        preventDoubleBooking(serviceProvider, timeSlot.getStartTime(), timeSlot.getEndTime(), timeSlotId);

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setServiceProvider(serviceProvider);
        appointment.setService(service);
        appointment.setTimeSlot(timeSlot);
        appointment.setAppointmentDateTime(timeSlot.getStartTime());
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setNotes(notes);

        timeSlotService.markAsBooked(timeSlot);
        return appointmentRepository.save(appointment);
    }

    public Appointment createAppointmentWithoutTimeSlot(Long customerId, Long serviceProviderId, Long serviceId, LocalDateTime appointmentDateTime, String notes) {
        Customer customer = findCustomer(customerId);
        ServiceProvider serviceProvider = findServiceProvider(serviceProviderId);
        Service service = findService(serviceId);

        validateProviderActive(serviceProvider);
        validateServiceAvailable(serviceProvider, service);
        preventDoubleBooking(serviceProvider, appointmentDateTime, appointmentDateTime.plusMinutes(service.getDurationMinutes()), null);

        Appointment appointment = new Appointment();
        appointment.setCustomer(customer);
        appointment.setServiceProvider(serviceProvider);
        appointment.setService(service);
        appointment.setAppointmentDateTime(appointmentDateTime);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointment.setNotes(notes);

        return appointmentRepository.save(appointment);
    }

    public Appointment cancelAppointment(Long appointmentId, String cancellationReason) {
        Appointment appointment = findAppointment(appointmentId);

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidAppointmentException("Appointment is already cancelled");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new InvalidAppointmentException("Cannot cancel a completed appointment");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancellationReason(cancellationReason);

        if (appointment.getTimeSlot() != null) {
            timeSlotService.markAsAvailable(appointment.getTimeSlot());
        }

        return appointmentRepository.save(appointment);
    }

    public Appointment updateStatus(Long appointmentId, AppointmentStatus status) {
        Appointment appointment = findAppointment(appointmentId);
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }

    public Appointment findById(Long id) {
        return findAppointment(id);
    }

    public List<Appointment> findByServiceProvider(Long serviceProviderId) {
        return appointmentRepository.findAll().stream()
                .filter(a -> a.getServiceProvider().getId().equals(serviceProviderId))
                .toList();
    }

    public List<Appointment> findByCustomer(Long customerId) {
        return appointmentRepository.findAll().stream()
                .filter(a -> a.getCustomer().getId().equals(customerId))
                .toList();
    }

    private void validateAppointmentCreation(Customer customer, ServiceProvider serviceProvider, Service service, TimeSlot timeSlot) {
        validateProviderActive(serviceProvider);
        validateServiceAvailable(serviceProvider, service);
        timeSlotService.validateAvailability(timeSlot);

        if (!timeSlot.getServiceProvider().getId().equals(serviceProvider.getId())) {
            throw new InvalidAppointmentException("Time slot does not belong to the specified service provider");
        }

        LocalDateTime serviceEndTime = timeSlot.getStartTime().plusMinutes(service.getDurationMinutes());
        if (serviceEndTime.isAfter(timeSlot.getEndTime())) {
            throw new InvalidAppointmentException("Service duration exceeds available time slot duration");
        }
    }

    private void validateProviderActive(ServiceProvider serviceProvider) {
        if (serviceProvider.getStatus() != ProviderStatus.ACTIVE) {
            throw new InvalidAppointmentException(
                    "Service provider is not active. Current status: " + serviceProvider.getStatus()
            );
        }
    }

    private void validateServiceAvailable(ServiceProvider serviceProvider, Service service) {
        Optional<ServiceProviderService> providerService = serviceProviderServiceRepository.findAll().stream()
                .filter(ps -> ps.getServiceProvider().getId().equals(serviceProvider.getId()))
                .filter(ps -> ps.getService().getId().equals(service.getId()))
                .findFirst();

        if (providerService.isEmpty()) {
            throw new InvalidAppointmentException(
                    "Service with id " + service.getId() + " is not offered by provider with id " + serviceProvider.getId()
            );
        }

        if (Boolean.FALSE.equals(providerService.get().getIsAvailable())) {
            throw new InvalidAppointmentException(
                    "Service with id " + service.getId() + " is not available from provider with id " + serviceProvider.getId()
            );
        }
    }

    private void preventDoubleBooking(ServiceProvider serviceProvider, LocalDateTime startTime, LocalDateTime endTime, Long excludeTimeSlotId) {
        List<Appointment> conflictingAppointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getServiceProvider().getId().equals(serviceProvider.getId()))
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .filter(a -> a.getStatus() != AppointmentStatus.COMPLETED)
                .filter(a -> {
                    LocalDateTime appointmentStart = a.getAppointmentDateTime();
                    LocalDateTime appointmentEnd = appointmentStart.plusMinutes(a.getService().getDurationMinutes());
                    return timesOverlap(startTime, endTime, appointmentStart, appointmentEnd);
                })
                .toList();

        if (!conflictingAppointments.isEmpty()) {
            throw new DoubleBookingException(
                    "Cannot create appointment. Provider already has an appointment during the requested time slot."
            );
        }

        if (excludeTimeSlotId != null) {
            List<Appointment> timeSlotConflicts = appointmentRepository.findAll().stream()
                    .filter(a -> a.getTimeSlot() != null)
                    .filter(a -> a.getTimeSlot().getId().equals(excludeTimeSlotId))
                    .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                    .filter(a -> a.getStatus() != AppointmentStatus.COMPLETED)
                    .toList();

            if (!timeSlotConflicts.isEmpty()) {
                throw new DoubleBookingException("Time slot is already booked by another appointment");
            }
        }
    }

    private boolean timesOverlap(LocalDateTime start1, LocalDateTime end1, LocalDateTime start2, LocalDateTime end2) {
        return start1.isBefore(end2) && start2.isBefore(end1);
    }

    private Customer findCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + customerId));
    }

    private ServiceProvider findServiceProvider(Long serviceProviderId) {
        return serviceProviderRepository.findById(serviceProviderId)
                .orElseThrow(() -> new IllegalArgumentException("Service provider not found with id: " + serviceProviderId));
    }

    private Service findService(Long serviceId) {
        return serviceRepository.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Service not found with id: " + serviceId));
    }

    private Appointment findAppointment(Long appointmentId) {
        return appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + appointmentId));
    }
}

