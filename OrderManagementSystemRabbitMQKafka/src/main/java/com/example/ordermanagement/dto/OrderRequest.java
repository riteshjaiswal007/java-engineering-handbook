package com.example.ordermanagement.dto;

import com.example.ordermanagement.entity.OrderStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class OrderRequest {
    @NotBlank @Size(max = 40)
    private String orderNumber;
    @NotBlank @Size(max = 120)
    private String customerName;
    @NotBlank @Size(max = 150)
    private String productName;
    @NotNull @Min(1)
    private Integer quantity;
    @NotNull @DecimalMin("0.01")
    private BigDecimal unitPrice;
    private OrderStatus status;

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
}
