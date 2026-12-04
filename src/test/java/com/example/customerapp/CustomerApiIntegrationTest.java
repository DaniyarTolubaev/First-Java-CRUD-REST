package com.example.customerapp;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.customerapp.entity.Customer;
import com.example.customerapp.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void clearCustomers() {
        customerRepository.deleteAll();
    }

    @Test
    void getsAllCustomers() throws Exception {
        customerRepository.save(new Customer("John", "Smith", "john@example.com"));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("John"));
    }

    @Test
    void getsCustomerById() throws Exception {
        Customer saved = customerRepository.save(
                new Customer("Jane", "Doe", "jane@example.com"));

        mockMvc.perform(get("/api/customers/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.email").value("jane@example.com"));
    }

    @Test
    void createsCustomer() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"John","lastName":"Smith","email":"john@example.com"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/customers/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void updatesCustomer() throws Exception {
        Customer saved = customerRepository.save(
                new Customer("Jane", "Doe", "jane@example.com"));

        mockMvc.perform(put("/api/customers/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Janet","lastName":"Doe","email":"janet@example.com"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Janet"))
                .andExpect(jsonPath("$.email").value("janet@example.com"));
    }

    @Test
    void deletesCustomer() throws Exception {
        Customer saved = customerRepository.save(
                new Customer("Jane", "Doe", "jane@example.com"));

        mockMvc.perform(delete("/api/customers/{id}", saved.getId()))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        org.junit.jupiter.api.Assertions.assertFalse(customerRepository.existsById(saved.getId()));
    }

    @Test
    void filtersByFirstOrLastNameCaseInsensitivelyAndPartially() throws Exception {
        customerRepository.save(new Customer("Jonathan", "Smith", "jonathan@example.com"));
        customerRepository.save(new Customer("Jane", "Doe", "jane@example.com"));

        mockMvc.perform(get("/api/customers").param("name", "MIT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].lastName").value("Smith"));
    }

    @Test
    void filtersByFirstNameCaseInsensitivelyAndPartially() throws Exception {
        customerRepository.save(new Customer("Jonathan", "Smith", "jonathan@example.com"));
        customerRepository.save(new Customer("Jane", "Doe", "jane@example.com"));

        mockMvc.perform(get("/api/customers").param("name", "JON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jonathan"));
    }

    @Test
    void emptyNameFilterReturnsAllCustomers() throws Exception {
        customerRepository.save(new Customer("John", "Smith", "john@example.com"));
        customerRepository.save(new Customer("Jane", "Doe", "jane@example.com"));

        mockMvc.perform(get("/api/customers").param("name", " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void returnsNotFoundForMissingCustomer() throws Exception {
        mockMvc.perform(get("/api/customers/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value(containsString("99999")));
    }

    @Test
    void returnsNotFoundWhenUpdatingMissingCustomer() throws Exception {
        mockMvc.perform(put("/api/customers/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"John","lastName":"Smith","email":"john@example.com"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsNotFoundWhenDeletingMissingCustomer() throws Exception {
        mockMvc.perform(delete("/api/customers/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsBadRequestForInvalidCustomerInput() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":"Smith","email":"not-an-email"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("firstName")))
                .andExpect(jsonPath("$.message").value(containsString("email")));
    }

    @Test
    void returnsBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("firstName")))
                .andExpect(jsonPath("$.message").value(containsString("lastName")))
                .andExpect(jsonPath("$.message").value(containsString("email")));
    }

    @Test
    void returnsJsonBadRequestForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(containsString("invalid JSON")));
    }

    @Test
    void returnsJsonBadRequestForNonNumericCustomerId() throws Exception {
        mockMvc.perform(get("/api/customers/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("not-a-number")));
    }
}
