package org.system.pricing.discount;

import org.springframework.stereotype.Component;

@Component
public class PercentageDiscount implements DiscountStrategy {

    public static final String CODE = "PERCENT_10";
    private static final double DISCOUNT_RATE = 0.10;

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public String getDescription() {
        return "全館 9 折（折抵 10%）";
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return Math.round(subtotal * DISCOUNT_RATE * 100.0) / 100.0;
    }
}
