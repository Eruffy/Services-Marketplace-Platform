package com.marketplace.catalog.service;

import com.marketplace.catalog.model.OfferStatus;
import com.marketplace.catalog.model.ServiceCategory;
import com.marketplace.catalog.model.ServiceOffer;
import com.marketplace.catalog.repository.ServiceCategoryRepository;
import com.marketplace.catalog.repository.ServiceOfferRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CatalogService {

    @Autowired
    private ServiceCategoryRepository categoryRepository;

    @Autowired
    private ServiceOfferRepository offerRepository;

    public ServiceCategory addCategory(ServiceCategory category) {
        return categoryRepository.save(category);
    }

    public List<ServiceCategory> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Optional<ServiceCategory> getCategoryById(Long id) {
        return categoryRepository.findById(id);
    }

    public ServiceOffer createOffer(ServiceOffer offer) {
        Optional<ServiceCategory> category = categoryRepository.findById(offer.getCategoryId());
        if (category.isPresent()) {
            offer.setCategoryName(category.get().getName());
        }
        offer.setStatus(OfferStatus.ACTIVE);
        return offerRepository.save(offer);
    }

    public List<ServiceOffer> getOffersByCategory(Long categoryId) {
        return offerRepository.findByCategoryIdAndStatus(categoryId, OfferStatus.ACTIVE);
    }

    public List<ServiceOffer> getOffersByProvider(Long providerId) {
        return offerRepository.findByProviderId(providerId);
    }

    public List<ServiceOffer> getCompletedOffersByProvider(Long providerId) {
        return offerRepository.findByProviderIdAndStatus(providerId, OfferStatus.COMPLETED);
    }

    public Optional<ServiceOffer> getOfferById(Long id) {
        return offerRepository.findById(id);
    }

    public ServiceOffer updateOffer(Long id, ServiceOffer updatedOffer) {
        ServiceOffer existing = offerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Offer not found with ID: " + id));

        if (updatedOffer.getPrice() != null) {
            existing.setPrice(updatedOffer.getPrice());
        }
        if (updatedOffer.getAvailableDate() != null) {
            existing.setAvailableDate(updatedOffer.getAvailableDate());
        }
        if (updatedOffer.getDescription() != null) {
            existing.setDescription(updatedOffer.getDescription());
        }

        return offerRepository.save(existing);
    }

    public ServiceOffer updateOfferStatus(Long id, OfferStatus status) {
        ServiceOffer existing = offerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Offer not found with ID: " + id));
        existing.setStatus(status);
        return offerRepository.save(existing);
    }

    public List<ServiceOffer> getAllOffers() {
        return offerRepository.findAll();
    }
}
