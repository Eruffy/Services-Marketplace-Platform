package com.marketplace.booking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ServiceRequestDTO {
    private Long customerId;
    private Long categoryId;
    private BigDecimal maxPrice;
    private LocalDate requiredDate;

    public ServiceRequestDTO() {}

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public LocalDate getRequiredDate() { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate) { this.requiredDate = requiredDate; }
}
