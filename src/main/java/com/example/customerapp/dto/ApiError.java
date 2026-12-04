package com.example.customerapp.dto;

public record ApiError(int status, String error, String message) {
}
