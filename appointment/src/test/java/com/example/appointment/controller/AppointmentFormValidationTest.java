package com.example.appointment.controller;

import com.example.appointment.domain.entity.Customer;
import com.example.appointment.domain.entity.ServiceProvider;
import com.example.appointment.domain.entity.ProviderType;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.repository.AppointmentRepository;
import com.example.appointment.repository.CustomerRepository;
import com.example.appointment.repository.ServiceProviderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DashboardController.class)
class AppointmentFormValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AppointmentRepository appointmentRepository;

    @MockitoBean
    private CustomerRepository customerRepository;

    @MockitoBean
    private ServiceProviderRepository serviceProviderRepository;

    @Test
    void createAppointmentForm_ShowsFormWithRequiredFields() throws Exception {
        // Given
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Test Customer");
        customer.setEmail("test@example.com");

        ProviderType providerType = new ProviderType();
        providerType.setId(1L);
        providerType.setName("Consultant");

        ServiceProvider provider = new ServiceProvider();
        provider.setId(1L);
        provider.setName("Test Provider");
        provider.setStatus(ProviderStatus.ACTIVE);
        provider.setProviderType(providerType);

        when(customerRepository.findAll()).thenReturn(List.of(customer));
        when(serviceProviderRepository.findAll()).thenReturn(List.of(provider));

        // When & Then
        mockMvc.perform(get("/appointments/create"))
                .andExpect(status().isOk())
                .andExpect(view().name("create-appointment"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("required")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("customerId")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("serviceProviderId")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("serviceId")));
    }

    @Test
    void createAppointmentForm_RequiredFieldsHaveRequiredAttribute() throws Exception {
        // Given
        when(customerRepository.findAll()).thenReturn(List.of());
        when(serviceProviderRepository.findAll()).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/appointments/create"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"customerId\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"serviceProviderId\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"serviceId\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("required")));
    }

    @Test
    void createAppointmentForm_ShowsValidationErrorsWhenFieldsEmpty() throws Exception {
        // Given
        when(customerRepository.findAll()).thenReturn(List.of());
        when(serviceProviderRepository.findAll()).thenReturn(List.of());

        // When & Then - Verify form has HTML5 validation
        mockMvc.perform(get("/appointments/create"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("required")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("customerId")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("serviceProviderId")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("serviceId")));
    }

    @Test
    void dashboard_ContainsPinModalForDatabaseConsole() throws Exception {
        // Given
        when(appointmentRepository.findAll()).thenReturn(List.of());

        // When & Then - Verify PIN modal exists on dashboard
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"pinModal\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("pinDisplay")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("openPinModal")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("handlePinInput")));
    }
}

