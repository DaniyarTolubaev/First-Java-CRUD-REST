package com.example.customerapp.dto;

import com.example.customerapp.entity.Customer;

public record CustomerResponse(Long id, String firstName, String lastName, String email) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail());
    }
}
