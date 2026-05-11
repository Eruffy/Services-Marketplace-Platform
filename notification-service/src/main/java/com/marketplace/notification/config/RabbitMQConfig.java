package com.marketplace.notification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String BOOKING_EXCHANGE = "booking.exchange";
    public static final String PAYMENTS_EXCHANGE = "payments.exchange";
    public static final String SERVICE_REQUEST_EXCHANGE = "service.request.exchange";
    public static final String CUSTOMER_NOTIFICATION_QUEUE = "customer.notifications.queue";
    public static final String PROVIDER_NOTIFICATION_QUEUE = "provider.notifications.queue";
    public static final String ADMIN_PAYMENT_FAILED_QUEUE = "admin.payment-failed.queue";
    public static final String SERVICE_REQUEST_QUEUE = "service.request.queue";
    public static final String PAYMENT_FAILED_KEY = "PaymentFailed";

    @Bean
    public FanoutExchange bookingExchange() {
        return new FanoutExchange(BOOKING_EXCHANGE);
    }

    @Bean
    public DirectExchange paymentsExchange() {
        return new DirectExchange(PAYMENTS_EXCHANGE);
    }

    @Bean
    public FanoutExchange serviceRequestExchange() {
        return new FanoutExchange(SERVICE_REQUEST_EXCHANGE);
    }

    @Bean
    public Queue customerNotificationQueue() {
        return new Queue(CUSTOMER_NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Queue providerNotificationQueue() {
        return new Queue(PROVIDER_NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Queue adminPaymentFailedQueue() {
        return new Queue(ADMIN_PAYMENT_FAILED_QUEUE, true);
    }

    @Bean
    public Queue serviceRequestQueue() {
        return new Queue(SERVICE_REQUEST_QUEUE, true);
    }

    @Bean
    public Binding customerBinding(Queue customerNotificationQueue, FanoutExchange bookingExchange) {
        return BindingBuilder.bind(customerNotificationQueue).to(bookingExchange);
    }

    @Bean
    public Binding providerBinding(Queue providerNotificationQueue, FanoutExchange bookingExchange) {
        return BindingBuilder.bind(providerNotificationQueue).to(bookingExchange);
    }

    @Bean
    public Binding adminPaymentFailedBinding(Queue adminPaymentFailedQueue, DirectExchange paymentsExchange) {
        return BindingBuilder.bind(adminPaymentFailedQueue).to(paymentsExchange).with(PAYMENT_FAILED_KEY);
    }

    @Bean
    public Binding serviceRequestBinding(Queue serviceRequestQueue, FanoutExchange serviceRequestExchange) {
        return BindingBuilder.bind(serviceRequestQueue).to(serviceRequestExchange);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
