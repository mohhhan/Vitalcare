package com.vitalcare.dto;

import java.math.BigDecimal;
import java.util.List;

public class OrderSummaryDto {

    private List<CartItemDto> items;
    private BigDecimal subtotal;
    private BigDecimal discount;
    private BigDecimal finalTotal;
    private boolean discountApplied;

    public OrderSummaryDto(List<CartItemDto> items, BigDecimal subtotal,
                           BigDecimal discount, BigDecimal finalTotal, boolean discountApplied) {
        this.items = items;
        this.subtotal = subtotal;
        this.discount = discount;
        this.finalTotal = finalTotal;
        this.discountApplied = discountApplied;
    }

    public List<CartItemDto> getItems() { return items; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getDiscount() { return discount; }
    public BigDecimal getFinalTotal() { return finalTotal; }
    public boolean isDiscountApplied() { return discountApplied; }
}
