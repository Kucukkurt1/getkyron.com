package com.example.appointment.controller;

import com.example.appointment.domain.entity.Appointment;
import com.example.appointment.domain.entity.Customer;
import com.example.appointment.domain.entity.ServiceProvider;
import com.example.appointment.domain.enums.AppointmentStatus;
import com.example.appointment.domain.enums.ProviderStatus;
import com.example.appointment.repository.AppointmentRepository;
import com.example.appointment.repository.CustomerRepository;
import com.example.appointment.repository.ServiceProviderRepository;
import com.example.appointment.repository.ServiceRepository;
import com.example.appointment.repository.TimeSlotRepository;
import com.example.appointment.service.AppointmentService;
import com.example.appointment.service.CustomerService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class DashboardController {

    private final AppointmentRepository appointmentRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final CustomerRepository customerRepository;
    private final ServiceRepository serviceRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final AppointmentService appointmentService;
    private final CustomerService customerService;

    public DashboardController(
            AppointmentRepository appointmentRepository,
            ServiceProviderRepository serviceProviderRepository,
            CustomerRepository customerRepository,
            ServiceRepository serviceRepository,
            TimeSlotRepository timeSlotRepository,
            AppointmentService appointmentService,
            CustomerService customerService) {
        this.appointmentRepository = appointmentRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.customerRepository = customerRepository;
        this.serviceRepository = serviceRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.appointmentService = appointmentService;
        this.customerService = customerService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login(Model model) {
        return "login";
    }

    @PostMapping("/login")
    public String loginProcess(@RequestParam String username, @RequestParam String password, RedirectAttributes redirectAttributes) {
        // For now, allow any login and redirect to dashboard
        // In production, implement proper authentication
        return "redirect:/dashboard";
    }

    @GetMapping("/signup")
    public String signup(Model model) {
        return "signup";
    }

    @PostMapping("/signup")
    public String signupProcess(
            @RequestParam String businessName,
            @RequestParam String ownerName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes) {
        // Validate password match
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match.");
            return "redirect:/signup";
        }
        
        // For now, just redirect to dashboard after signup
        // In production, create user account and implement proper authentication
        redirectAttributes.addFlashAttribute("success", "Account created successfully! Welcome to Kyron.");
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Get all appointments for the dashboard
        List<Appointment> appointments = appointmentRepository.findAll();
        model.addAttribute("appointments", appointments);
        model.addAttribute("activePage", "dashboard");
        
        // Calculate status counts
        long scheduledCount = appointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED)
                .count();
        long confirmedCount = appointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CONFIRMED)
                .count();
        long cancelledCount = appointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED)
                .count();
        
        model.addAttribute("scheduledCount", scheduledCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("cancelledCount", cancelledCount);
        
        return "dashboard";
    }

    @GetMapping("/appointments")
    public String appointments(Model model) {
        List<Appointment> appointments = appointmentRepository.findAll();
        model.addAttribute("appointments", appointments);
        model.addAttribute("activePage", "appointments");
        return "appointments";
    }

    @GetMapping("/providers")
    public String providers(Model model) {
        List<ServiceProvider> providers = serviceProviderRepository.findAll();
        model.addAttribute("providers", providers);
        model.addAttribute("activePage", "providers");
        return "providers";
    }

    @GetMapping("/customers")
    public String customers(@RequestParam(required = false) String search, Model model) {
        List<Customer> customers;
        if (search != null && !search.trim().isEmpty()) {
            customers = customerService.searchByNameOrPhone(search);
            model.addAttribute("searchQuery", search);
        } else {
            customers = customerRepository.findAll();
        }
        model.addAttribute("customers", customers);
        model.addAttribute("activePage", "customers");
        return "customers";
    }

    @GetMapping("/customers/{id}")
    public String customerDetail(@PathVariable Long id, Model model) {
        Customer customer = customerService.findById(id);
        List<Appointment> appointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getCustomer().getId().equals(id))
                .toList();
        model.addAttribute("customer", customer);
        model.addAttribute("appointments", appointments);
        model.addAttribute("activePage", "customers");
        return "customer-detail";
    }

    @GetMapping("/customers/edit/{id}")
    public String editCustomerForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Customer customer = customerRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
            model.addAttribute("customer", customer);
            model.addAttribute("activePage", "customers");
            return "edit-customer";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Customer not found.");
            return "redirect:/customers";
        }
    }

    @PostMapping("/customers/update")
    public String updateCustomer(
            @RequestParam Long id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String address,
            RedirectAttributes redirectAttributes) {
        try {
            Customer customer = customerRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
            customer.setName(name);
            customer.setEmail(email);
            customer.setPhoneNumber(phoneNumber);
            customer.setAddress(address);
            
            customerRepository.save(customer);
            redirectAttributes.addFlashAttribute("success", "Customer updated successfully!");
            return "redirect:/customers";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Customer not found.");
            return "redirect:/customers";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update customer: " + e.getMessage());
            return "redirect:/customers/edit/" + id;
        }
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("activePage", "settings");
        return "settings";
    }

    @GetMapping("/appointments/create")
    public String createAppointmentForm(Model model) {
        model.addAttribute("activePage", "appointments");
        model.addAttribute("customers", customerRepository.findAll());
        model.addAttribute("providers", serviceProviderRepository.findAll());
        model.addAttribute("services", serviceRepository.findAll());
        // Preserve form data on error
        if (!model.containsAttribute("customerId")) {
            model.addAttribute("customerId", "");
        }
        if (!model.containsAttribute("serviceProviderId")) {
            model.addAttribute("serviceProviderId", "");
        }
        if (!model.containsAttribute("serviceId")) {
            model.addAttribute("serviceId", "");
        }
        if (!model.containsAttribute("appointmentDateTime")) {
            model.addAttribute("appointmentDateTime", "");
        }
        if (!model.containsAttribute("notes")) {
            model.addAttribute("notes", "");
        }
        return "create-appointment";
    }

    @GetMapping("/appointments/new")
    public String newAppointmentForm(Model model) {
        model.addAttribute("activePage", "appointments");
        model.addAttribute("customers", customerRepository.findAll());
        model.addAttribute("providers", serviceProviderRepository.findAll());
        model.addAttribute("services", serviceRepository.findAll());
        // Preserve form data on error
        if (!model.containsAttribute("customerId")) {
            model.addAttribute("customerId", "");
        }
        if (!model.containsAttribute("serviceProviderId")) {
            model.addAttribute("serviceProviderId", "");
        }
        if (!model.containsAttribute("serviceId")) {
            model.addAttribute("serviceId", "");
        }
        if (!model.containsAttribute("appointmentDateTime")) {
            model.addAttribute("appointmentDateTime", "");
        }
        if (!model.containsAttribute("notes")) {
            model.addAttribute("notes", "");
        }
        return "create-appointment";
    }

    @PostMapping("/appointments/save")
    public String saveAppointment(
            @RequestParam Long customerId,
            @RequestParam Long serviceProviderId,
            @RequestParam Long serviceId,
            @RequestParam(required = false) String notes,
            @RequestParam(required = false) String appointmentDateTime,
            RedirectAttributes redirectAttributes) {
        try {
            if (appointmentDateTime == null || appointmentDateTime.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Please provide appointment date and time");
                // Preserve form data
                redirectAttributes.addFlashAttribute("customerId", customerId);
                redirectAttributes.addFlashAttribute("serviceProviderId", serviceProviderId);
                redirectAttributes.addFlashAttribute("serviceId", serviceId);
                redirectAttributes.addFlashAttribute("notes", notes);
                return "redirect:/appointments/create";
            }
            // Create appointment without time slot (using date/time)
            // datetime-local input returns format: "2024-01-15T10:00"
            LocalDateTime dateTime = LocalDateTime.parse(appointmentDateTime);
            appointmentService.createAppointmentWithoutTimeSlot(
                    customerId, serviceProviderId, serviceId, dateTime, notes);
            redirectAttributes.addFlashAttribute("success", "Appointment created successfully!");
            return "redirect:/appointments";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to create appointment: " + e.getMessage());
            // Preserve form data on error
            redirectAttributes.addFlashAttribute("customerId", customerId);
            redirectAttributes.addFlashAttribute("serviceProviderId", serviceProviderId);
            redirectAttributes.addFlashAttribute("serviceId", serviceId);
            redirectAttributes.addFlashAttribute("appointmentDateTime", appointmentDateTime);
            redirectAttributes.addFlashAttribute("notes", notes);
            return "redirect:/appointments/create";
        }
    }

    @PostMapping("/customers/quick-add")
    public String quickAddCustomer(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String address,
            RedirectAttributes redirectAttributes) {
        try {
            Customer customer = customerService.createCustomer(name, email, phoneNumber, address);
            redirectAttributes.addFlashAttribute("success", "Customer added successfully! Please select them from the dropdown.");
            redirectAttributes.addFlashAttribute("newCustomerId", customer.getId());
            return "redirect:/appointments/create";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add customer: " + e.getMessage());
            // Preserve form data
            redirectAttributes.addFlashAttribute("customerName", name);
            redirectAttributes.addFlashAttribute("customerEmail", email);
            redirectAttributes.addFlashAttribute("customerPhone", phoneNumber);
            redirectAttributes.addFlashAttribute("customerAddress", address);
            return "redirect:/appointments/create";
        }
    }

    @GetMapping("/appointments/cancel/{id}")
    public String cancelAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            appointmentService.cancelAppointment(id, "Cancelled by administrator");
            redirectAttributes.addFlashAttribute("success", "Appointment cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to cancel appointment: " + e.getMessage());
        }
        return "redirect:/appointments";
    }

    @GetMapping("/appointments/delete/{id}")
    public String deleteAppointment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Appointment appointment = appointmentRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
            
            // Only allow permanent deletion if appointment is already cancelled or completed
            if (appointment.getStatus() != AppointmentStatus.CANCELLED && appointment.getStatus() != AppointmentStatus.COMPLETED) {
                redirectAttributes.addFlashAttribute("error", "Only cancelled or completed appointments can be permanently deleted. Please cancel the appointment first.");
                return "redirect:/appointments";
            }
            
            appointmentRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Appointment permanently deleted successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Appointment not found.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete appointment: " + e.getMessage());
        }
        return "redirect:/appointments";
    }

    @GetMapping("/providers/create")
    public String createProviderForm(Model model) {
        model.addAttribute("activePage", "providers");
        return "create-provider";
    }

    @PostMapping("/providers/save")
    public String saveProvider(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String address,
            @RequestParam String role,
            @RequestParam(required = false, defaultValue = "ACTIVE") String status,
            RedirectAttributes redirectAttributes) {
        try {
            ServiceProvider provider;
            if (id != null) {
                // Update existing provider
                provider = serviceProviderRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Provider not found"));
            } else {
                // Create new provider
                provider = new ServiceProvider();
            }
            provider.setName(name);
            provider.setEmail(email);
            provider.setPhoneNumber(phoneNumber);
            provider.setAddress(address);
            provider.setRole(role);
            provider.setStatus(ProviderStatus.valueOf(status));
            
            serviceProviderRepository.save(provider);
            redirectAttributes.addFlashAttribute("success", id != null ? "Service provider updated successfully!" : "Service provider created successfully!");
            return "redirect:/providers";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save provider: " + e.getMessage());
            return id != null ? "redirect:/providers/edit/" + id : "redirect:/providers/create";
        }
    }

    @GetMapping("/providers/edit/{id}")
    public String editProviderForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            ServiceProvider provider = serviceProviderRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Provider not found"));
            model.addAttribute("provider", provider);
            model.addAttribute("activePage", "providers");
            return "edit-provider";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", "Provider not found.");
            return "redirect:/providers";
        }
    }

    @GetMapping("/providers/delete/{id}")
    public String deleteProvider(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            // 1. Appointment'lardaki timeSlot referanslarını kaldır (eğer bu provider'a aitse)
            appointmentRepository.findAll().stream()
                    .filter(a -> a.getTimeSlot() != null && a.getTimeSlot().getServiceProvider() != null && 
                               a.getTimeSlot().getServiceProvider().getId().equals(id))
                    .forEach(a -> {
                        a.setTimeSlot(null);
                        appointmentRepository.save(a);
                    });
            
            // 2. TimeSlot'ları sil (nullable = false olduğu için silmemiz gerekiyor)
            timeSlotRepository.findAll().stream()
                    .filter(ts -> ts.getServiceProvider() != null && ts.getServiceProvider().getId().equals(id))
                    .forEach(ts -> timeSlotRepository.delete(ts));
            
            // 3. Appointment'lardaki serviceProvider referanslarını NULL yap
            appointmentRepository.findAll().stream()
                    .filter(a -> a.getServiceProvider() != null && a.getServiceProvider().getId().equals(id))
                    .forEach(a -> {
                        a.setServiceProvider(null);
                        appointmentRepository.save(a);
                    });
            
            // 4. Artık provider hiçbir yere bağlı değil, güvenle sil
            serviceProviderRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Service provider başarıyla silindi!");
            return "redirect:/providers";
        } catch (Exception e) {
            System.err.println("DELETE ERROR: " + e.getClass().getName() + ": " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Çalışan silinirken bir hata oluştu: " + e.getMessage());
            return "redirect:/providers";
        }
    }

    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("services", serviceRepository.findAll());
        model.addAttribute("activePage", "services");
        return "services";
    }

    @GetMapping("/services/create")
    public String createServiceForm(Model model) {
        model.addAttribute("activePage", "services");
        return "create-service";
    }

    @PostMapping("/services/save")
    public String saveService(
            @RequestParam(required = false) Long id,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam Integer durationMinutes,
            @RequestParam(required = false) String basePrice,
            @RequestParam(required = false) String category,
            RedirectAttributes redirectAttributes) {
        try {
            com.example.appointment.domain.entity.Service service;
            if (id != null) {
                service = serviceRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Service not found"));
            } else {
                service = new com.example.appointment.domain.entity.Service();
            }
            
            service.setName(name);
            service.setDescription(description != null && !description.isEmpty() ? description : null);
            service.setDurationMinutes(durationMinutes);
            if (basePrice != null && !basePrice.isEmpty()) {
                service.setBasePrice(new java.math.BigDecimal(basePrice));
            }
            service.setCategory(category != null && !category.isEmpty() ? category : null);
            
            serviceRepository.save(service);
            redirectAttributes.addFlashAttribute("success", id != null ? "Service updated successfully!" : "Service created successfully!");
            return "redirect:/services";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to save service: " + e.getMessage());
            return id != null ? "redirect:/services/edit/" + id : "redirect:/services/create";
        }
    }

    @GetMapping("/services/edit/{id}")
    public String editServiceForm(@PathVariable Long id, Model model) {
        com.example.appointment.domain.entity.Service service = serviceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Service not found"));
        model.addAttribute("service", service);
        model.addAttribute("activePage", "services");
        return "create-service";
    }

    @GetMapping("/services/delete/{id}")
    public String deleteService(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            serviceRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Service deleted successfully!");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Bu hizmet aktif randevularla bağlantılı olduğu için silinemedi.");
        } catch (jakarta.persistence.EntityNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", "Hizmet bulunamadı.");
        } catch (Exception e) {
            String errorMessage = e.getMessage();
            if (errorMessage != null && (errorMessage.contains("referential integrity") || 
                                         errorMessage.contains("foreign key constraint") ||
                                         errorMessage.contains("constraint violation"))) {
                redirectAttributes.addFlashAttribute("error", "Bu hizmet aktif randevularla bağlantılı olduğu için silinemedi.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Hizmet silinirken bir hata oluştu: " + (errorMessage != null ? errorMessage : "Bilinmeyen bir hata oluştu."));
            }
        }
        return "redirect:/services";
    }
}

