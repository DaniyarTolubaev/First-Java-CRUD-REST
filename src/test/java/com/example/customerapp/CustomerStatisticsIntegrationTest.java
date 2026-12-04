package com.example.customerapp;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
class CustomerStatisticsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void prepareCustomers() {
        customerRepository.deleteAll();
        customerRepository.save(new Customer("One", "Example", "one@example.com"));
        customerRepository.save(new Customer("Two", "Example", "two@example.com"));
    }

    @Test
    void returnsFiveCustomersAndContributorIdInStatisticsResponse() throws Exception {
        customerRepository.save(new Customer("Three", "Example", "three@example.com"));
        customerRepository.save(new Customer("Four", "Example", "four@example.com"));
        customerRepository.save(new Customer("Five", "Example", "five@example.com"));

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"totalCustomers":5,"contributorStudentId":"73495"}
                        """, true));
    }

    @Test
    void returnsZeroWhenThereAreNoCustomers() throws Exception {
        customerRepository.deleteAll();

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"totalCustomers":0,"contributorStudentId":"73495"}
                        """, true));
    }

    @Test
    void customerCountChangesAfterCreateAndDelete() throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"Three","lastName":"Example","email":"three@example.com"}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(3));

        Long createdCustomerId = customerRepository.findAll().stream()
                .filter(customer -> customer.getEmail().equals("three@example.com"))
                .findFirst()
                .orElseThrow()
                .getId();
        mockMvc.perform(delete("/api/customers/{id}", createdCustomerId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCustomers").value(2));
    }
}
