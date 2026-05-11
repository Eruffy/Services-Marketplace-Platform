package com.marketplace.catalog.repository;

import com.marketplace.catalog.model.OfferStatus;
import com.marketplace.catalog.model.ServiceOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceOfferRepository extends JpaRepository<ServiceOffer, Long> {

    List<ServiceOffer> findByCategoryIdAndStatus(Long categoryId, OfferStatus status);

    List<ServiceOffer> findByProviderId(Long providerId);

    List<ServiceOffer> findByProviderIdAndStatus(Long providerId, OfferStatus status);
}
