package com.loan.controllers;

import com.loan.dto.ApiResponse;
import com.loan.entities.Scheme;
import com.loan.repository.SchemeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicController {
    private final SchemeRepository schemeRepository;

    @GetMapping("/schemes")
    public ResponseEntity<ApiResponse> getSchemes() {
        List<Scheme> schemes = schemeRepository.findByActiveTrueOrderByCreatedAtDesc();
        return ResponseEntity.ok(new ApiResponse("Active schemes", true, schemes));
    }

    @GetMapping("/scheme/{id}")
    public ResponseEntity<ApiResponse> getScheme(@PathVariable Long id) {
        Scheme s = schemeRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Not found"));
        return ResponseEntity.ok(new ApiResponse("Scheme", true, s));
    }
}
