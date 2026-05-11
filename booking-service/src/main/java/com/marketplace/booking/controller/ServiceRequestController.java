package com.marketplace.booking.controller;

import com.marketplace.booking.dto.ServiceRequestDTO;
import com.marketplace.booking.model.ServiceRequest;
import com.marketplace.booking.service.ServiceRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-requests")
public class ServiceRequestController {

    @Autowired
    private ServiceRequestService requestService;

    @PostMapping
    public ResponseEntity<?> createRequest(@RequestBody ServiceRequestDTO dto) {
        try {
            ServiceRequest request = requestService.createServiceRequest(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(request);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{requestId}/accept")
    public ResponseEntity<?> acceptRequest(@PathVariable Long requestId, @RequestBody Map<String, Long> body) {
        try {
            Long providerId = body.get("providerId");
            ServiceRequest request = requestService.acceptRequest(requestId, providerId);
            return ResponseEntity.ok(request);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<ServiceRequest>> getCustomerRequests(@PathVariable Long customerId) {
        return ResponseEntity.ok(requestService.getRequestsByCustomer(customerId));
    }

    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<ServiceRequest>> getProviderRequests(@PathVariable Long providerId) {
        return ResponseEntity.ok(requestService.getRequestsForProvider(providerId));
    }

    @GetMapping("/matched")
    public ResponseEntity<List<ServiceRequest>> getMatchedRequests() {
        return ResponseEntity.ok(requestService.getMatchedRequests());
    }

    @GetMapping
    public ResponseEntity<List<ServiceRequest>> getAllRequests() {
        return ResponseEntity.ok(requestService.getAllRequests());
    }
}
