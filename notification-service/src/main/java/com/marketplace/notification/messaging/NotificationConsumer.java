package com.marketplace.notification.messaging;

import com.marketplace.notification.config.RabbitMQConfig;
import com.marketplace.notification.model.Notification;
import com.marketplace.notification.service.NotificationService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationConsumer {

    @Autowired
    private NotificationService notificationService;

    
    @RabbitListener(queues = RabbitMQConfig.CUSTOMER_NOTIFICATION_QUEUE)
    public void handleCustomerNotification(Map<String, Object> event) {
        System.out.println("[NotificationConsumer] Customer notification received: " + event);

        String eventType = (String) event.getOrDefault("eventType", "UNKNOWN");
        Long customerId = toLong(event.get("customerId"));

        if (customerId == null) {
            System.err.println("[NotificationConsumer] Customer ID is null, skipping notification");
            return;
        }

        String message;
        if ("BOOKING_CONFIRMED".equals(eventType)) {
            message = String.format("Your booking has been confirmed! Service: %s, Provider: %s, Date: %s, Price: $%s",
                event.getOrDefault("serviceDescription", "N/A"),
                event.getOrDefault("providerName", "N/A"),
                event.getOrDefault("serviceDate", "N/A"),
                event.getOrDefault("price", "N/A"));
        } else if ("BOOKING_REJECTED".equals(eventType)) {
            message = String.format("Your booking has been rejected. Reason: %s",
                event.getOrDefault("reason", "Unknown reason"));
        } else {
            message = "Notification: " + event.toString();
        }

        Notification notification = new Notification(customerId, "CUSTOMER", eventType, message);
        notificationService.saveNotification(notification);
        System.out.println("[NotificationConsumer] Customer notification saved: " + message);
    }

    
    @RabbitListener(queues = RabbitMQConfig.PROVIDER_NOTIFICATION_QUEUE)
    public void handleProviderNotification(Map<String, Object> event) {
        System.out.println("[NotificationConsumer] Provider notification received: " + event);

        String eventType = (String) event.getOrDefault("eventType", "UNKNOWN");
        Long providerId = toLong(event.get("providerId"));

        if (providerId == null) {
            System.err.println("[NotificationConsumer] Provider ID is null, skipping notification");
            return;
        }

        String message;
        if ("BOOKING_CONFIRMED".equals(eventType)) {
            message = String.format("New booking received! Customer: %s, Service: %s, Date: %s, Price: $%s",
                event.getOrDefault("customerName", "N/A"),
                event.getOrDefault("serviceDescription", "N/A"),
                event.getOrDefault("serviceDate", "N/A"),
                event.getOrDefault("price", "N/A"));
        } else if ("BOOKING_REJECTED".equals(eventType)) {
            message = String.format("A booking attempt was rejected. Reason: %s",
                event.getOrDefault("reason", "Unknown reason"));
        } else {
            message = "Notification: " + event.toString();
        }

        Notification notification = new Notification(providerId, "PROVIDER", eventType, message);
        notificationService.saveNotification(notification);
        System.out.println("[NotificationConsumer] Provider notification saved: " + message);
    }

    
    @RabbitListener(queues = RabbitMQConfig.ADMIN_PAYMENT_FAILED_QUEUE)
    public void handlePaymentFailedNotification(Map<String, Object> event) {
        System.out.println("[NotificationConsumer] Admin payment failure notification received: " + event);

        String message = String.format("PAYMENT FAILURE ALERT: Customer ID: %s, Reason: %s, Amount: $%s",
            event.getOrDefault("customerId", "N/A"),
            event.getOrDefault("reason", "Unknown"),
            event.getOrDefault("price", "N/A"));
        Notification notification = new Notification(0L, "ADMIN", "PAYMENT_FAILED", message);
        notificationService.saveNotification(notification);
        System.out.println("[NotificationConsumer] Admin payment failure notification saved: " + message);
    }

    @RabbitListener(queues = RabbitMQConfig.SERVICE_REQUEST_QUEUE)
    public void handleServiceRequestNotification(Map<String, Object> event) {
        System.out.println("[NotificationConsumer] Service request match received: " + event);

        Long providerId = toLong(event.get("providerId"));
        if (providerId == null) {
            System.err.println("[NotificationConsumer] Provider ID is null in service request event");
            return;
        }

        String message = String.format(
            "New customer request matches your service! Customer: %s, Category: %s, Budget: $%s, Date: %s",
            event.getOrDefault("customerName", "N/A"),
            event.getOrDefault("categoryName", "N/A"),
            event.getOrDefault("maxPrice", "N/A"),
            event.getOrDefault("requiredDate", "N/A"));

        Notification notification = new Notification(providerId, "PROVIDER", "SERVICE_REQUEST_MATCH", message);
        notificationService.saveNotification(notification);
        System.out.println("[NotificationConsumer] Service request notification saved for provider: " + providerId);
    }

    private Long toLong(Object value) {
        if (value == null) return null;
        if (value instanceof Long) return (Long) value;
        if (value instanceof Integer) return ((Integer) value).longValue();
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
