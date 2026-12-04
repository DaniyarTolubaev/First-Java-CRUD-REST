package com.example.customerapp.controller;

import com.example.customerapp.dto.ApplicationInfo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationInfoController {

    @GetMapping("/api/info")
    public ResponseEntity<ApplicationInfo> getInfo() {
        return ResponseEntity.ok(new ApplicationInfo(
                "73588", "First-Java-CRUD-REST", "1.0.0"));
    }
}
