package com.vitalcare.dto;

import com.vitalcare.model.Medicine;
import java.math.BigDecimal;

public class CartItemDto {

    private Medicine medicine;
    private int quantity;
    private BigDecimal lineTotal;

    public CartItemDto(Medicine medicine, int quantity) {
        this.medicine = medicine;
        this.quantity = quantity;
        this.lineTotal = medicine.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public Medicine getMedicine() { return medicine; }
    public int getQuantity() { return quantity; }
    public BigDecimal getLineTotal() { return lineTotal; }
}
