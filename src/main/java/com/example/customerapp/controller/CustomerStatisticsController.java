package com.example.customerapp.controller;

import com.example.customerapp.dto.CustomerStatistics;
import com.example.customerapp.service.CustomerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerStatisticsController {

    private final CustomerService customerService;
    private final String contributorStudentId;

    public CustomerStatisticsController(
            CustomerService customerService,
            @Value("${app.contributor-student-id:PARTNER_STUDENT_ID}") String contributorStudentId) {
        this.customerService = customerService;
        this.contributorStudentId = contributorStudentId;
    }

    @GetMapping("/statistics")
    public ResponseEntity<CustomerStatistics> getStatistics() {
        return ResponseEntity.ok(new CustomerStatistics(customerService.count(), contributorStudentId));
    }
}
