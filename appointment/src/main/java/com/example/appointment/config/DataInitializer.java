package com.example.appointment.config;

import com.example.appointment.domain.entity.*;
import com.example.appointment.domain.enums.AppointmentStatus;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.domain.enums.TimeSlotStatus;
import com.example.appointment.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProviderTypeRepository providerTypeRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CustomerRepository customerRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceProviderServiceRepository serviceProviderServiceRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final AppointmentRepository appointmentRepository;

    public DataInitializer(
            ProviderTypeRepository providerTypeRepository,
            ServiceProviderRepository serviceProviderRepository,
            CustomerRepository customerRepository,
            ServiceRepository serviceRepository,
            ServiceProviderServiceRepository serviceProviderServiceRepository,
            TimeSlotRepository timeSlotRepository,
            AppointmentRepository appointmentRepository) {
        this.providerTypeRepository = providerTypeRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.customerRepository = customerRepository;
        this.serviceRepository = serviceRepository;
        this.serviceProviderServiceRepository = serviceProviderServiceRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Only initialize if database is empty
        if (customerRepository.count() > 0) {
            return;
        }

        // Create Provider Types
        ProviderType consultantType = new ProviderType();
        consultantType.setName("Consultant");
        consultantType.setDescription("Professional consultant");
        consultantType = providerTypeRepository.save(consultantType);

        ProviderType specialistType = new ProviderType();
        specialistType.setName("Specialist");
        specialistType.setDescription("Specialized service provider");
        specialistType = providerTypeRepository.save(specialistType);

        // Create Service Providers
        ServiceProvider provider1 = new ServiceProvider();
        provider1.setName("John Smith");
        provider1.setEmail("john.smith@example.com");
        provider1.setPhoneNumber("555-0101");
        provider1.setAddress("123 Business Center Dr");
        provider1.setStatus(ProviderStatus.ACTIVE);
        provider1.setProviderType(consultantType);
        provider1 = serviceProviderRepository.save(provider1);

        ServiceProvider provider2 = new ServiceProvider();
        provider2.setName("Sarah Johnson");
        provider2.setEmail("sarah.johnson@example.com");
        provider2.setPhoneNumber("555-0102");
        provider2.setAddress("456 Professional Plaza");
        provider2.setStatus(ProviderStatus.ACTIVE);
        provider2.setProviderType(consultantType);
        provider2 = serviceProviderRepository.save(provider2);

        ServiceProvider provider3 = new ServiceProvider();
        provider3.setName("Michael Brown");
        provider3.setEmail("michael.brown@example.com");
        provider3.setPhoneNumber("555-0103");
        provider3.setStatus(ProviderStatus.ACTIVE);
        provider3.setProviderType(specialistType);
        provider3 = serviceProviderRepository.save(provider3);

        // Create Customers
        Customer customer1 = new Customer();
        customer1.setName("Alice Williams");
        customer1.setEmail("alice.williams@example.com");
        customer1.setPhoneNumber("555-1001");
        customer1.setAddress("789 Main Street");
        customer1 = customerRepository.save(customer1);

        Customer customer2 = new Customer();
        customer2.setName("Bob Davis");
        customer2.setEmail("bob.davis@example.com");
        customer2.setPhoneNumber("555-1002");
        customer2.setAddress("321 Oak Avenue");
        customer2 = customerRepository.save(customer2);

        Customer customer3 = new Customer();
        customer3.setName("Carol Martinez");
        customer3.setEmail("carol.martinez@example.com");
        customer3.setPhoneNumber("555-1003");
        customer3 = customerRepository.save(customer3);

        // Create Services
        Service consultation = new Service();
        consultation.setName("General Consultation");
        consultation.setDescription("Standard medical consultation");
        consultation.setDurationMinutes(30);
        consultation.setBasePrice(new BigDecimal("150.00"));
        consultation.setCategory("Medical");
        consultation = serviceRepository.save(consultation);

        Service therapy = new Service();
        therapy.setName("Therapy Session");
        therapy.setDescription("One-on-one therapy session");
        therapy.setDurationMinutes(60);
        therapy.setBasePrice(new BigDecimal("200.00"));
        therapy.setCategory("Mental Health");
        therapy = serviceRepository.save(therapy);

        Service followUp = new Service();
        followUp.setName("Follow-up Visit");
        followUp.setDescription("Follow-up appointment");
        followUp.setDurationMinutes(15);
        followUp.setBasePrice(new BigDecimal("100.00"));
        followUp.setCategory("Medical");
        followUp = serviceRepository.save(followUp);

        // Create ServiceProviderService relationships
        ServiceProviderService sps1 = new ServiceProviderService();
        sps1.setServiceProvider(provider1);
        sps1.setService(consultation);
        sps1.setPrice(new BigDecimal("150.00"));
        sps1.setIsAvailable(true);
        serviceProviderServiceRepository.save(sps1);

        ServiceProviderService sps2 = new ServiceProviderService();
        sps2.setServiceProvider(provider1);
        sps2.setService(followUp);
        sps2.setPrice(new BigDecimal("100.00"));
        sps2.setIsAvailable(true);
        serviceProviderServiceRepository.save(sps2);

        ServiceProviderService sps3 = new ServiceProviderService();
        sps3.setServiceProvider(provider2);
        sps3.setService(consultation);
        sps3.setPrice(new BigDecimal("160.00"));
        sps3.setIsAvailable(true);
        serviceProviderServiceRepository.save(sps3);

        ServiceProviderService sps4 = new ServiceProviderService();
        sps4.setServiceProvider(provider3);
        sps4.setService(therapy);
        sps4.setPrice(new BigDecimal("200.00"));
        sps4.setIsAvailable(true);
        serviceProviderServiceRepository.save(sps4);

        // Create Time Slots
        LocalDateTime now = LocalDateTime.now();
        TimeSlot slot1 = new TimeSlot();
        slot1.setServiceProvider(provider1);
        slot1.setStartTime(now.plusDays(1).withHour(9).withMinute(0));
        slot1.setEndTime(now.plusDays(1).withHour(9).withMinute(30));
        slot1.setStatus(TimeSlotStatus.BOOKED);
        slot1 = timeSlotRepository.save(slot1);

        TimeSlot slot2 = new TimeSlot();
        slot2.setServiceProvider(provider1);
        slot2.setStartTime(now.plusDays(2).withHour(10).withMinute(0));
        slot2.setEndTime(now.plusDays(2).withHour(10).withMinute(30));
        slot2.setStatus(TimeSlotStatus.AVAILABLE);
        slot2 = timeSlotRepository.save(slot2);

        TimeSlot slot3 = new TimeSlot();
        slot3.setServiceProvider(provider2);
        slot3.setStartTime(now.plusDays(1).withHour(14).withMinute(0));
        slot3.setEndTime(now.plusDays(1).withHour(14).withMinute(30));
        slot3.setStatus(TimeSlotStatus.BOOKED);
        slot3 = timeSlotRepository.save(slot3);

        TimeSlot slot4 = new TimeSlot();
        slot4.setServiceProvider(provider3);
        slot4.setStartTime(now.plusDays(3).withHour(11).withMinute(0));
        slot4.setEndTime(now.plusDays(3).withHour(12).withMinute(0));
        slot4.setStatus(TimeSlotStatus.AVAILABLE);
        slot4 = timeSlotRepository.save(slot4);

        // Create Appointments
        Appointment appointment1 = new Appointment();
        appointment1.setCustomer(customer1);
        appointment1.setServiceProvider(provider1);
        appointment1.setService(consultation);
        appointment1.setTimeSlot(slot1);
        appointment1.setAppointmentDateTime(slot1.getStartTime());
        appointment1.setStatus(AppointmentStatus.SCHEDULED);
        appointment1.setNotes("Regular consultation");
        appointmentRepository.save(appointment1);

        Appointment appointment2 = new Appointment();
        appointment2.setCustomer(customer2);
        appointment2.setServiceProvider(provider2);
        appointment2.setService(consultation);
        appointment2.setTimeSlot(slot3);
        appointment2.setAppointmentDateTime(slot3.getStartTime());
        appointment2.setStatus(AppointmentStatus.CONFIRMED);
        appointment2.setNotes("First visit");
        appointmentRepository.save(appointment2);

        Appointment appointment3 = new Appointment();
        appointment3.setCustomer(customer3);
        appointment3.setServiceProvider(provider1);
        appointment3.setService(followUp);
        appointment3.setAppointmentDateTime(now.plusDays(5).withHour(15).withMinute(0));
        appointment3.setStatus(AppointmentStatus.SCHEDULED);
        appointment3.setNotes("Follow-up from last visit");
        appointmentRepository.save(appointment3);

        Appointment appointment4 = new Appointment();
        appointment4.setCustomer(customer1);
        appointment4.setServiceProvider(provider3);
        appointment4.setService(therapy);
        appointment4.setAppointmentDateTime(now.plusDays(7).withHour(10).withMinute(0));
        appointment4.setStatus(AppointmentStatus.SCHEDULED);
        appointment4.setNotes("Weekly session");
        appointmentRepository.save(appointment4);

        Appointment appointment5 = new Appointment();
        appointment5.setCustomer(customer2);
        appointment5.setServiceProvider(provider1);
        appointment5.setService(consultation);
        appointment5.setAppointmentDateTime(now.minusDays(2).withHour(11).withMinute(0));
        appointment5.setStatus(AppointmentStatus.COMPLETED);
        appointment5.setNotes("Completed successfully");
        appointmentRepository.save(appointment5);
    }
}

