package com.marketplace.booking.service;

import com.marketplace.booking.config.RabbitMQConfig;
import com.marketplace.booking.dto.BookingRequest;
import com.marketplace.booking.dto.ServiceRequestDTO;
import com.marketplace.booking.model.ServiceRequest;
import com.marketplace.booking.model.ServiceRequestStatus;
import com.marketplace.booking.repository.ServiceRequestRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class ServiceRequestService {

    @Autowired
    private ServiceRequestRepository requestRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private BookingOrchestrationService bookingService;

    @Value("${user.service.url}")
    private String userServiceUrl;

    @Value("${catalog.service.url}")
    private String catalogServiceUrl;

    @SuppressWarnings("unchecked")
    public ServiceRequest createServiceRequest(ServiceRequestDTO dto) {
        Map<String, Object> customer;
        try {
            ResponseEntity<Map> resp = restTemplate.getForEntity(
                userServiceUrl + "/users/" + dto.getCustomerId(), Map.class);
            customer = resp.getBody();
        } catch (Exception e) {
            throw new RuntimeException("Customer not found");
        }

        ServiceRequest request = new ServiceRequest();
        request.setCustomerId(dto.getCustomerId());
        request.setCustomerName((String) customer.get("username"));
        request.setCategoryId(dto.getCategoryId());
        request.setMaxPrice(dto.getMaxPrice());
        request.setRequiredDate(dto.getRequiredDate());
        request.setStatus(ServiceRequestStatus.PENDING);

        try {
            ResponseEntity<Map> catResp = restTemplate.getForEntity(
                catalogServiceUrl + "/categories/" + dto.getCategoryId(), Map.class);
            if (catResp.getBody() != null) {
                request.setCategoryName((String) catResp.getBody().get("name"));
            }
        } catch (Exception e) {
            request.setCategoryName("Unknown");
        }

        List<Map> offers;
        try {
            ResponseEntity<List> offersResp = restTemplate.getForEntity(
                catalogServiceUrl + "/offers?categoryId=" + dto.getCategoryId(), List.class);
            offers = offersResp.getBody() != null ? offersResp.getBody() : new ArrayList<>();
        } catch (Exception e) {
            offers = new ArrayList<>();
        }

        Map<String, Object> matchedOffer = null;
        for (Object obj : offers) {
            Map<String, Object> offer = (Map<String, Object>) obj;
            BigDecimal offerPrice = new BigDecimal(offer.get("price").toString());

            if (offerPrice.compareTo(dto.getMaxPrice()) <= 0) {
                matchedOffer = offer;
                break;
            }
        }

        if (matchedOffer != null) {
            request.setMatchedOfferId(Long.valueOf(matchedOffer.get("id").toString()));
            request.setMatchedProviderId(Long.valueOf(matchedOffer.get("providerId").toString()));
            request.setStatus(ServiceRequestStatus.MATCHED);
        }

        request = requestRepository.save(request);

        if (matchedOffer != null) {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "SERVICE_REQUEST_MATCH");
            event.put("requestId", request.getId());
            event.put("customerId", request.getCustomerId());
            event.put("customerName", request.getCustomerName());
            event.put("categoryName", request.getCategoryName());
            event.put("maxPrice", request.getMaxPrice());
            event.put("requiredDate", request.getRequiredDate().toString());
            event.put("providerId", request.getMatchedProviderId());
            event.put("offerId", request.getMatchedOfferId());
            event.put("message", "New customer request matches your service! Category: "
                + request.getCategoryName() + ", Budget: $" + request.getMaxPrice()
                + ", Date: " + request.getRequiredDate());

            rabbitTemplate.convertAndSend(RabbitMQConfig.SERVICE_REQUEST_EXCHANGE, "", event);
        }

        return request;
    }

    public ServiceRequest acceptRequest(Long requestId, Long providerId) {
        ServiceRequest request = requestRepository.findById(requestId)
            .orElseThrow(() -> new RuntimeException("Service request not found"));

        if (request.getStatus() != ServiceRequestStatus.MATCHED) {
            throw new RuntimeException("Request is not in MATCHED status");
        }

        if (!request.getMatchedProviderId().equals(providerId)) {
            throw new RuntimeException("This request is not matched to you");
        }

        request.setStatus(ServiceRequestStatus.ACCEPTED);
        requestRepository.save(request);

        BookingRequest bookingReq = new BookingRequest();
        bookingReq.setCustomerId(request.getCustomerId());
        bookingReq.setOfferId(request.getMatchedOfferId());

        try {
            bookingService.createBooking(bookingReq);
            request.setStatus(ServiceRequestStatus.BOOKED);
            requestRepository.save(request);
        } catch (Exception e) {
            request.setStatus(ServiceRequestStatus.MATCHED);
            requestRepository.save(request);
            throw new RuntimeException("Booking failed: " + e.getMessage());
        }

        return request;
    }

    public List<ServiceRequest> getRequestsByCustomer(Long customerId) {
        return requestRepository.findByCustomerId(customerId);
    }

    public List<ServiceRequest> getPendingRequests() {
        return requestRepository.findByStatus(ServiceRequestStatus.PENDING);
    }

    public List<ServiceRequest> getMatchedRequests() {
        return requestRepository.findByStatus(ServiceRequestStatus.MATCHED);
    }

    public List<ServiceRequest> getRequestsForProvider(Long providerId) {
        return requestRepository.findByMatchedProviderId(providerId);
    }

    public List<ServiceRequest> getAllRequests() {
        return requestRepository.findAll();
    }
}
