package com.marketplace.catalog.controller;

import com.marketplace.catalog.model.OfferStatus;
import com.marketplace.catalog.model.ServiceOffer;
import com.marketplace.catalog.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/offers")
public class ServiceOfferController {

    @Autowired
    private CatalogService catalogService;

    
    @PostMapping
    public ResponseEntity<?> createOffer(@RequestBody ServiceOffer offer) {
        try {
            ServiceOffer saved = catalogService.createOffer(offer);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    
    @GetMapping
    public ResponseEntity<List<ServiceOffer>> getOffers(
            @RequestParam(required = false) Long categoryId) {
        if (categoryId != null) {
            return ResponseEntity.ok(catalogService.getOffersByCategory(categoryId));
        }
        return ResponseEntity.ok(catalogService.getAllOffers());
    }

    
    @GetMapping("/provider/{providerId}")
    public ResponseEntity<List<ServiceOffer>> getOffersByProvider(@PathVariable Long providerId) {
        return ResponseEntity.ok(catalogService.getOffersByProvider(providerId));
    }

    
    @GetMapping("/provider/{providerId}/completed")
    public ResponseEntity<List<ServiceOffer>> getCompletedOffers(@PathVariable Long providerId) {
        return ResponseEntity.ok(catalogService.getCompletedOffersByProvider(providerId));
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<?> getOfferById(@PathVariable Long id) {
        return catalogService.getOfferById(id)
                .map(o -> ResponseEntity.ok((Object) o))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Offer not found")));
    }

    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateOffer(@PathVariable Long id, @RequestBody ServiceOffer offer) {
        try {
            ServiceOffer updated = catalogService.updateOffer(id, offer);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOfferStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            OfferStatus status = OfferStatus.valueOf(body.get("status"));
            ServiceOffer updated = catalogService.updateOfferStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}
