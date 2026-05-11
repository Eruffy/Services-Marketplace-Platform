package com.marketplace.booking.service;

import com.marketplace.booking.dto.BookingRequest;
import com.marketplace.booking.messaging.BookingEventPublisher;
import com.marketplace.booking.model.Booking;
import com.marketplace.booking.model.BookingStatus;
import com.marketplace.booking.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingOrchestrationService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BookingEventPublisher eventPublisher;

    @Value("${user.service.url}")
    private String userServiceUrl;

    @Value("${catalog.service.url}")
    private String catalogServiceUrl;

    
    @SuppressWarnings("unchecked")
    public Booking createBooking(BookingRequest request) {
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("customerId", request.getCustomerId());
        eventData.put("offerId", request.getOfferId());
        eventData.put("timestamp", LocalDateTime.now().toString());

        try {
            Map<String, Object> offer;
            try {
                ResponseEntity<Map> offerResponse = restTemplate.getForEntity(
                    catalogServiceUrl + "/offers/" + request.getOfferId(), Map.class);
                offer = offerResponse.getBody();
            } catch (Exception e) {
                eventData.put("reason", "Service offer not found or catalog service unavailable");
                eventPublisher.publishBookingRejected(eventData);
                throw new RuntimeException("Failed to fetch offer: " + e.getMessage());
            }

            if (offer == null) {
                eventData.put("reason", "Service offer not found");
                eventPublisher.publishBookingRejected(eventData);
                throw new RuntimeException("Service offer not found");
            }
            String offerStatus = (String) offer.get("status");
            if (!"ACTIVE".equals(offerStatus)) {
                eventData.put("reason", "Service offer is not available (status: " + offerStatus + ")");
                eventPublisher.publishBookingRejected(eventData);
                throw new RuntimeException("Service offer is not available. Current status: " + offerStatus);
            }

            BigDecimal price = new BigDecimal(offer.get("price").toString());
            Long providerId = Long.valueOf(offer.get("providerId").toString());
            String serviceDescription = (String) offer.get("description");
            String serviceDateStr = (String) offer.get("availableDate");
            LocalDate serviceDate = LocalDate.parse(serviceDateStr);

            eventData.put("price", price);
            eventData.put("providerId", providerId);
            eventData.put("serviceDescription", serviceDescription);
            Map<String, Object> customer;
            try {
                ResponseEntity<Map> customerResponse = restTemplate.getForEntity(
                    userServiceUrl + "/users/" + request.getCustomerId(), Map.class);
                customer = customerResponse.getBody();
            } catch (Exception e) {
                eventData.put("reason", "Customer not found or user service unavailable");
                eventPublisher.publishBookingRejected(eventData);
                throw new RuntimeException("Failed to fetch customer: " + e.getMessage());
            }

            String customerName = (String) customer.get("username");
            eventData.put("customerName", customerName);
            Map<String, Object> provider;
            try {
                ResponseEntity<Map> providerResponse = restTemplate.getForEntity(
                    userServiceUrl + "/users/" + providerId, Map.class);
                provider = providerResponse.getBody();
            } catch (Exception e) {
                provider = new HashMap<>();
                provider.put("username", "Unknown Provider");
            }
            String providerName = (String) provider.get("username");
            eventData.put("providerName", providerName);
            Map<String, Object> wallet;
            try {
                ResponseEntity<Map> walletResponse = restTemplate.getForEntity(
                    userServiceUrl + "/users/" + request.getCustomerId() + "/wallet", Map.class);
                wallet = walletResponse.getBody();
            } catch (Exception e) {
                eventData.put("reason", "Failed to check wallet balance");
                eventPublisher.publishBookingRejected(eventData);
                throw new RuntimeException("Failed to check wallet: " + e.getMessage());
            }

            BigDecimal balance = new BigDecimal(wallet.get("balance").toString());
            if (balance.compareTo(price) < 0) {
                eventData.put("reason", "Insufficient wallet balance. Required: $" + price + ", Available: $" + balance);
                eventPublisher.publishBookingRejected(eventData);
                eventPublisher.publishPaymentFailed(eventData);
                throw new RuntimeException("Insufficient wallet balance. Required: $" + price + ", Available: $" + balance);
            }
            Map<String, Object> deductRequest = new HashMap<>();
            deductRequest.put("amount", price);
            try {
                restTemplate.postForEntity(
                    userServiceUrl + "/users/" + request.getCustomerId() + "/wallet/deduct",
                    deductRequest, Map.class);
            } catch (Exception e) {
                eventData.put("reason", "Payment deduction failed");
                eventPublisher.publishBookingRejected(eventData);
                eventPublisher.publishPaymentFailed(eventData);
                throw new RuntimeException("Failed to deduct from wallet: " + e.getMessage());
            }
            Map<String, String> statusUpdate = new HashMap<>();
            statusUpdate.put("status", "BOOKED");
            try {
                restTemplate.put(catalogServiceUrl + "/offers/" + request.getOfferId() + "/status", statusUpdate);
            } catch (Exception e) {
                Map<String, Object> refundRequest = new HashMap<>();
                refundRequest.put("amount", price);
                try {
                    restTemplate.postForEntity(
                        userServiceUrl + "/users/" + request.getCustomerId() + "/wallet/refund",
                        refundRequest, Map.class);
                } catch (Exception refundEx) {
                    System.err.println("CRITICAL: Refund failed after offer status update failure: " + refundEx.getMessage());
                }
                eventData.put("reason", "Failed to update offer status. Payment refunded.");
                eventPublisher.publishBookingRejected(eventData);
                throw new RuntimeException("Failed to mark offer as booked. Payment has been refunded.");
            }
            Booking booking = new Booking();
            booking.setCustomerId(request.getCustomerId());
            booking.setCustomerName(customerName);
            booking.setProviderId(providerId);
            booking.setProviderName(providerName);
            booking.setOfferId(request.getOfferId());
            booking.setServiceDescription(serviceDescription);
            booking.setPrice(price);
            booking.setServiceDate(serviceDate);
            booking.setStatus(BookingStatus.CONFIRMED);
            booking = bookingRepository.save(booking);
            eventData.put("bookingId", booking.getId());
            eventData.put("status", "CONFIRMED");
            eventData.put("message", "Booking confirmed! " + serviceDescription + " by " + providerName + " on " + serviceDate + " for $" + price);
            eventPublisher.publishBookingConfirmed(eventData);

            return booking;

        } catch (RuntimeException e) {
            throw e;
        }
    }

    public List<Booking> getBookingsByCustomer(Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    public List<Booking> getBookingsByProvider(Long providerId) {
        return bookingRepository.findByProviderId(providerId);
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Optional<Booking> getBookingById(Long id) {
        return bookingRepository.findById(id);
    }
}
