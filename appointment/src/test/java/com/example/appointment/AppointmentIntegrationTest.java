package com.example.appointment;

import com.example.appointment.domain.entity.*;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.domain.enums.TimeSlotStatus;
import com.example.appointment.repository.*;
import com.example.appointment.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AppointmentIntegrationTest {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private ProviderTypeRepository providerTypeRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private ServiceProviderServiceRepository serviceProviderServiceRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    private Customer savedCustomer;
    private ServiceProvider savedServiceProvider;
    private Service savedService;
    private TimeSlot savedTimeSlot;

    @BeforeEach
    void setUp() {
        // Clear existing data
        appointmentRepository.deleteAll();
        timeSlotRepository.deleteAll();
        serviceProviderServiceRepository.deleteAll();
        serviceRepository.deleteAll();
        serviceProviderRepository.deleteAll();
        customerRepository.deleteAll();
        providerTypeRepository.deleteAll();

        // Create and save ProviderType
        ProviderType providerType = new ProviderType();
        providerType.setName("Doctor");
        providerType.setDescription("Medical Doctor");
        ProviderType savedProviderType = providerTypeRepository.save(providerType);

        // Create and save Customer
        Customer customer = new Customer();
        customer.setName("John Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhoneNumber("123-456-7890");
        savedCustomer = customerRepository.save(customer);

        // Create and save ServiceProvider with ACTIVE status
        ServiceProvider serviceProvider = new ServiceProvider();
        serviceProvider.setName("Dr. Jane Smith");
        serviceProvider.setEmail("jane.smith@example.com");
        serviceProvider.setPhoneNumber("987-654-3210");
        serviceProvider.setStatus(ProviderStatus.ACTIVE);
        serviceProvider.setProviderType(savedProviderType);
        savedServiceProvider = serviceProviderRepository.save(serviceProvider);

        // Create and save Service
        Service service = new Service();
        service.setName("General Consultation");
        service.setDescription("General medical consultation");
        service.setDurationMinutes(30);
        service.setBasePrice(new BigDecimal("150.00"));
        savedService = serviceRepository.save(service);

        // Create and save ServiceProviderService (link provider with service)
        ServiceProviderService serviceProviderService = new ServiceProviderService();
        serviceProviderService.setServiceProvider(savedServiceProvider);
        serviceProviderService.setService(savedService);
        serviceProviderService.setPrice(new BigDecimal("150.00"));
        serviceProviderService.setIsAvailable(true);
        serviceProviderServiceRepository.save(serviceProviderService);

        // Create and save TimeSlot with AVAILABLE status
        TimeSlot timeSlot = new TimeSlot();
        timeSlot.setServiceProvider(savedServiceProvider);
        timeSlot.setStartTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0));
        timeSlot.setEndTime(LocalDateTime.now().plusDays(1).withHour(10).withMinute(30).withSecond(0).withNano(0));
        timeSlot.setStatus(TimeSlotStatus.AVAILABLE);
        savedTimeSlot = timeSlotRepository.save(timeSlot);
    }

    @Test
    void createAppointment_IntegrationTest() {
        // Given - Initial state
        assertThat(appointmentRepository.count()).isEqualTo(0);
        
        // Verify TimeSlot is AVAILABLE before appointment creation
        TimeSlot initialTimeSlot = timeSlotRepository.findById(savedTimeSlot.getId())
                .orElseThrow(() -> new AssertionError("TimeSlot should exist"));
        assertThat(initialTimeSlot.getStatus()).isEqualTo(TimeSlotStatus.AVAILABLE);

        // When - Create appointment using the service
        Appointment createdAppointment = appointmentService.createAppointment(
                savedCustomer.getId(),
                savedServiceProvider.getId(),
                savedService.getId(),
                savedTimeSlot.getId(),
                "Integration test appointment"
        );

        // Then - Verify appointment was created
        assertThat(createdAppointment).isNotNull();
        assertThat(createdAppointment.getId()).isNotNull();

        // Verify appointmentRepository.count() is now 1
        assertThat(appointmentRepository.count()).isEqualTo(1);

        // Fetch the appointment from the database
        Appointment fetchedAppointment = appointmentRepository.findById(createdAppointment.getId())
                .orElseThrow(() -> new AssertionError("Appointment should exist in database"));

        // Verify Customer name matches
        assertThat(fetchedAppointment.getCustomer().getName()).isEqualTo(savedCustomer.getName());
        assertThat(fetchedAppointment.getCustomer().getId()).isEqualTo(savedCustomer.getId());

        // Verify Service name matches
        assertThat(fetchedAppointment.getService().getName()).isEqualTo(savedService.getName());
        assertThat(fetchedAppointment.getService().getId()).isEqualTo(savedService.getId());

        // Verify TimeSlot status in database has automatically changed to BOOKED
        TimeSlot updatedTimeSlot = timeSlotRepository.findById(savedTimeSlot.getId())
                .orElseThrow(() -> new AssertionError("TimeSlot should exist in database"));
        assertThat(updatedTimeSlot.getStatus()).isEqualTo(TimeSlotStatus.BOOKED);

        // Additional verifications
        assertThat(fetchedAppointment.getServiceProvider().getId()).isEqualTo(savedServiceProvider.getId());
        assertThat(fetchedAppointment.getTimeSlot().getId()).isEqualTo(savedTimeSlot.getId());
        assertThat(fetchedAppointment.getNotes()).isEqualTo("Integration test appointment");
    }
}

