package com.example.appointment.domain.entity;

import com.example.appointment.domain.enums.AppointmentStatus;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.domain.enums.TimeSlotStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EntityTest {

    @Test
    void testAppointment() {
        // Test default constructor
        Appointment appointment1 = new Appointment();
        assertThat(appointment1).isNotNull();

        // Test parameterized constructor
        Customer customer = new Customer("John Doe", "john@example.com");
        ServiceProvider serviceProvider = new ServiceProvider("Dr. Smith", "dr@example.com", new ProviderType());
        Service service = new Service("Consultation", 30, new BigDecimal("100.00"));
        LocalDateTime dateTime = LocalDateTime.now().plusDays(1);
        
        Appointment appointment2 = new Appointment(customer, serviceProvider, service, dateTime);
        assertThat(appointment2.getCustomer()).isEqualTo(customer);
        assertThat(appointment2.getServiceProvider()).isEqualTo(serviceProvider);
        assertThat(appointment2.getService()).isEqualTo(service);
        assertThat(appointment2.getAppointmentDateTime()).isEqualTo(dateTime);

        // Test getters and setters
        appointment1.setId(1L);
        assertThat(appointment1.getId()).isEqualTo(1L);

        appointment1.setCustomer(customer);
        assertThat(appointment1.getCustomer()).isEqualTo(customer);

        appointment1.setServiceProvider(serviceProvider);
        assertThat(appointment1.getServiceProvider()).isEqualTo(serviceProvider);

        appointment1.setService(service);
        assertThat(appointment1.getService()).isEqualTo(service);

        TimeSlot timeSlot = new TimeSlot();
        appointment1.setTimeSlot(timeSlot);
        assertThat(appointment1.getTimeSlot()).isEqualTo(timeSlot);

        appointment1.setAppointmentDateTime(dateTime);
        assertThat(appointment1.getAppointmentDateTime()).isEqualTo(dateTime);

        appointment1.setStatus(AppointmentStatus.CONFIRMED);
        assertThat(appointment1.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);

        appointment1.setNotes("Test notes");
        assertThat(appointment1.getNotes()).isEqualTo("Test notes");

        appointment1.setCancellationReason("Cancelled");
        assertThat(appointment1.getCancellationReason()).isEqualTo("Cancelled");

        LocalDateTime createdAt = LocalDateTime.now();
        appointment1.setCreatedAt(createdAt);
        assertThat(appointment1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        appointment1.setUpdatedAt(updatedAt);
        assertThat(appointment1.getUpdatedAt()).isEqualTo(updatedAt);

        appointment1.setVersion(1L);
        assertThat(appointment1.getVersion()).isEqualTo(1L);
    }

    @Test
    void testCustomer() {
        // Test default constructor
        Customer customer1 = new Customer();
        assertThat(customer1).isNotNull();

        // Test parameterized constructor
        Customer customer2 = new Customer("Jane Doe", "jane@example.com");
        assertThat(customer2.getName()).isEqualTo("Jane Doe");
        assertThat(customer2.getEmail()).isEqualTo("jane@example.com");

        // Test getters and setters
        customer1.setId(1L);
        assertThat(customer1.getId()).isEqualTo(1L);

        customer1.setName("John Smith");
        assertThat(customer1.getName()).isEqualTo("John Smith");

        customer1.setEmail("john.smith@example.com");
        assertThat(customer1.getEmail()).isEqualTo("john.smith@example.com");

        customer1.setPhoneNumber("123-456-7890");
        assertThat(customer1.getPhoneNumber()).isEqualTo("123-456-7890");

        customer1.setAddress("123 Main St");
        assertThat(customer1.getAddress()).isEqualTo("123 Main St");

        List<Appointment> appointments = new ArrayList<>();
        customer1.setAppointments(appointments);
        assertThat(customer1.getAppointments()).isEqualTo(appointments);

        LocalDateTime createdAt = LocalDateTime.now();
        customer1.setCreatedAt(createdAt);
        assertThat(customer1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        customer1.setUpdatedAt(updatedAt);
        assertThat(customer1.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void testService() {
        // Test default constructor
        Service service1 = new Service();
        assertThat(service1).isNotNull();

        // Test parameterized constructor
        Service service2 = new Service("Massage", 60, new BigDecimal("150.00"));
        assertThat(service2.getName()).isEqualTo("Massage");
        assertThat(service2.getDurationMinutes()).isEqualTo(60);
        assertThat(service2.getBasePrice()).isEqualTo(new BigDecimal("150.00"));

        // Test getters and setters
        service1.setId(1L);
        assertThat(service1.getId()).isEqualTo(1L);

        service1.setName("Haircut");
        assertThat(service1.getName()).isEqualTo("Haircut");

        service1.setDescription("Professional haircut");
        assertThat(service1.getDescription()).isEqualTo("Professional haircut");

        service1.setDurationMinutes(45);
        assertThat(service1.getDurationMinutes()).isEqualTo(45);

        service1.setBasePrice(new BigDecimal("50.00"));
        assertThat(service1.getBasePrice()).isEqualTo(new BigDecimal("50.00"));

        service1.setCategory("Beauty");
        assertThat(service1.getCategory()).isEqualTo("Beauty");

        List<ServiceProviderService> providerServices = new ArrayList<>();
        service1.setProviderServices(providerServices);
        assertThat(service1.getProviderServices()).isEqualTo(providerServices);

        List<Appointment> appointments = new ArrayList<>();
        service1.setAppointments(appointments);
        assertThat(service1.getAppointments()).isEqualTo(appointments);

        LocalDateTime createdAt = LocalDateTime.now();
        service1.setCreatedAt(createdAt);
        assertThat(service1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        service1.setUpdatedAt(updatedAt);
        assertThat(service1.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void testServiceProvider() {
        // Test default constructor
        ServiceProvider provider1 = new ServiceProvider();
        assertThat(provider1).isNotNull();

        // Test parameterized constructor
        ProviderType providerType = new ProviderType("Doctor", "Medical professional");
        ServiceProvider provider2 = new ServiceProvider("Dr. Brown", "brown@example.com", providerType);
        assertThat(provider2.getName()).isEqualTo("Dr. Brown");
        assertThat(provider2.getEmail()).isEqualTo("brown@example.com");
        assertThat(provider2.getProviderType()).isEqualTo(providerType);

        // Test getters and setters
        provider1.setId(1L);
        assertThat(provider1.getId()).isEqualTo(1L);

        provider1.setName("Dr. White");
        assertThat(provider1.getName()).isEqualTo("Dr. White");

        provider1.setEmail("white@example.com");
        assertThat(provider1.getEmail()).isEqualTo("white@example.com");

        provider1.setPhoneNumber("555-1234");
        assertThat(provider1.getPhoneNumber()).isEqualTo("555-1234");

        provider1.setAddress("456 Oak Ave");
        assertThat(provider1.getAddress()).isEqualTo("456 Oak Ave");

        provider1.setStatus(ProviderStatus.INACTIVE);
        assertThat(provider1.getStatus()).isEqualTo(ProviderStatus.INACTIVE);

        provider1.setProviderType(providerType);
        assertThat(provider1.getProviderType()).isEqualTo(providerType);

        List<ServiceProviderService> providerServices = new ArrayList<>();
        provider1.setProviderServices(providerServices);
        assertThat(provider1.getProviderServices()).isEqualTo(providerServices);

        List<Schedule> schedules = new ArrayList<>();
        provider1.setSchedules(schedules);
        assertThat(provider1.getSchedules()).isEqualTo(schedules);

        List<TimeSlot> timeSlots = new ArrayList<>();
        provider1.setTimeSlots(timeSlots);
        assertThat(provider1.getTimeSlots()).isEqualTo(timeSlots);

        List<Appointment> appointments = new ArrayList<>();
        provider1.setAppointments(appointments);
        assertThat(provider1.getAppointments()).isEqualTo(appointments);

        LocalDateTime createdAt = LocalDateTime.now();
        provider1.setCreatedAt(createdAt);
        assertThat(provider1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        provider1.setUpdatedAt(updatedAt);
        assertThat(provider1.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void testTimeSlot() {
        // Test default constructor
        TimeSlot timeSlot1 = new TimeSlot();
        assertThat(timeSlot1).isNotNull();

        // Test parameterized constructor
        ServiceProvider serviceProvider = new ServiceProvider();
        LocalDateTime startTime = LocalDateTime.now().plusDays(1);
        LocalDateTime endTime = startTime.plusMinutes(30);
        TimeSlot timeSlot2 = new TimeSlot(serviceProvider, startTime, endTime);
        assertThat(timeSlot2.getServiceProvider()).isEqualTo(serviceProvider);
        assertThat(timeSlot2.getStartTime()).isEqualTo(startTime);
        assertThat(timeSlot2.getEndTime()).isEqualTo(endTime);

        // Test getters and setters
        timeSlot1.setId(1L);
        assertThat(timeSlot1.getId()).isEqualTo(1L);

        timeSlot1.setServiceProvider(serviceProvider);
        assertThat(timeSlot1.getServiceProvider()).isEqualTo(serviceProvider);

        timeSlot1.setStartTime(startTime);
        assertThat(timeSlot1.getStartTime()).isEqualTo(startTime);

        timeSlot1.setEndTime(endTime);
        assertThat(timeSlot1.getEndTime()).isEqualTo(endTime);

        timeSlot1.setStatus(TimeSlotStatus.BOOKED);
        assertThat(timeSlot1.getStatus()).isEqualTo(TimeSlotStatus.BOOKED);

        Appointment appointment = new Appointment();
        timeSlot1.setAppointment(appointment);
        assertThat(timeSlot1.getAppointment()).isEqualTo(appointment);

        LocalDateTime createdAt = LocalDateTime.now();
        timeSlot1.setCreatedAt(createdAt);
        assertThat(timeSlot1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        timeSlot1.setUpdatedAt(updatedAt);
        assertThat(timeSlot1.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void testSchedule() {
        // Test default constructor
        Schedule schedule1 = new Schedule();
        assertThat(schedule1).isNotNull();

        // Test parameterized constructor
        ServiceProvider serviceProvider = new ServiceProvider();
        Schedule schedule2 = new Schedule(serviceProvider, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0));
        assertThat(schedule2.getServiceProvider()).isEqualTo(serviceProvider);
        assertThat(schedule2.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(schedule2.getStartTime()).isEqualTo(LocalTime.of(9, 0));
        assertThat(schedule2.getEndTime()).isEqualTo(LocalTime.of(17, 0));

        // Test getters and setters
        schedule1.setId(1L);
        assertThat(schedule1.getId()).isEqualTo(1L);

        schedule1.setServiceProvider(serviceProvider);
        assertThat(schedule1.getServiceProvider()).isEqualTo(serviceProvider);

        schedule1.setDayOfWeek(DayOfWeek.TUESDAY);
        assertThat(schedule1.getDayOfWeek()).isEqualTo(DayOfWeek.TUESDAY);

        schedule1.setStartTime(LocalTime.of(8, 0));
        assertThat(schedule1.getStartTime()).isEqualTo(LocalTime.of(8, 0));

        schedule1.setEndTime(LocalTime.of(16, 0));
        assertThat(schedule1.getEndTime()).isEqualTo(LocalTime.of(16, 0));

        schedule1.setBreakStartTime(LocalTime.of(12, 0));
        assertThat(schedule1.getBreakStartTime()).isEqualTo(LocalTime.of(12, 0));

        schedule1.setBreakEndTime(LocalTime.of(13, 0));
        assertThat(schedule1.getBreakEndTime()).isEqualTo(LocalTime.of(13, 0));

        schedule1.setTimezone("UTC");
        assertThat(schedule1.getTimezone()).isEqualTo("UTC");

        schedule1.setIsActive(false);
        assertThat(schedule1.getIsActive()).isFalse();

        LocalDateTime createdAt = LocalDateTime.now();
        schedule1.setCreatedAt(createdAt);
        assertThat(schedule1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        schedule1.setUpdatedAt(updatedAt);
        assertThat(schedule1.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void testServiceProviderService() {
        // Test default constructor
        ServiceProviderService sps1 = new ServiceProviderService();
        assertThat(sps1).isNotNull();

        // Test parameterized constructor
        ServiceProvider serviceProvider = new ServiceProvider();
        Service service = new Service();
        ServiceProviderService sps2 = new ServiceProviderService(serviceProvider, service);
        assertThat(sps2.getServiceProvider()).isEqualTo(serviceProvider);
        assertThat(sps2.getService()).isEqualTo(service);

        // Test getters and setters
        sps1.setId(1L);
        assertThat(sps1.getId()).isEqualTo(1L);

        sps1.setServiceProvider(serviceProvider);
        assertThat(sps1.getServiceProvider()).isEqualTo(serviceProvider);

        sps1.setService(service);
        assertThat(sps1.getService()).isEqualTo(service);

        sps1.setPrice(new BigDecimal("120.00"));
        assertThat(sps1.getPrice()).isEqualTo(new BigDecimal("120.00"));

        sps1.setIsAvailable(false);
        assertThat(sps1.getIsAvailable()).isFalse();

        LocalDateTime createdAt = LocalDateTime.now();
        sps1.setCreatedAt(createdAt);
        assertThat(sps1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        sps1.setUpdatedAt(updatedAt);
        assertThat(sps1.getUpdatedAt()).isEqualTo(updatedAt);
    }

    @Test
    void testProviderType() {
        // Test default constructor
        ProviderType providerType1 = new ProviderType();
        assertThat(providerType1).isNotNull();

        // Test parameterized constructor
        ProviderType providerType2 = new ProviderType("Nurse", "Healthcare professional");
        assertThat(providerType2.getName()).isEqualTo("Nurse");
        assertThat(providerType2.getDescription()).isEqualTo("Healthcare professional");

        // Test getters and setters
        providerType1.setId(1L);
        assertThat(providerType1.getId()).isEqualTo(1L);

        providerType1.setName("Therapist");
        assertThat(providerType1.getName()).isEqualTo("Therapist");

        providerType1.setDescription("Mental health professional");
        assertThat(providerType1.getDescription()).isEqualTo("Mental health professional");

        List<ServiceProvider> serviceProviders = new ArrayList<>();
        providerType1.setServiceProviders(serviceProviders);
        assertThat(providerType1.getServiceProviders()).isEqualTo(serviceProviders);

        LocalDateTime createdAt = LocalDateTime.now();
        providerType1.setCreatedAt(createdAt);
        assertThat(providerType1.getCreatedAt()).isEqualTo(createdAt);

        LocalDateTime updatedAt = LocalDateTime.now();
        providerType1.setUpdatedAt(updatedAt);
        assertThat(providerType1.getUpdatedAt()).isEqualTo(updatedAt);
    }
}

