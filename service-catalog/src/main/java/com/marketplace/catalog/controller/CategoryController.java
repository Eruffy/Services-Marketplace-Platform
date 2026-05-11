package com.marketplace.catalog.controller;

import com.marketplace.catalog.model.ServiceCategory;
import com.marketplace.catalog.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CatalogService catalogService;

    
    @PostMapping
    public ResponseEntity<?> addCategory(@RequestBody ServiceCategory category) {
        try {
            ServiceCategory saved = catalogService.addCategory(category);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    
    @GetMapping
    public ResponseEntity<List<ServiceCategory>> getAllCategories() {
        return ResponseEntity.ok(catalogService.getAllCategories());
    }

    
    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoryById(@PathVariable Long id) {
        return catalogService.getCategoryById(id)
                .map(c -> ResponseEntity.ok((Object) c))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Category not found")));
    }
}
