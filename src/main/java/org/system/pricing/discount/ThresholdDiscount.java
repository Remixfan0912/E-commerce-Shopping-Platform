package org.system.pricing.discount;

import org.springframework.stereotype.Component;

@Component
public class ThresholdDiscount implements DiscountStrategy {

    public static final String CODE = "THRESHOLD_2000";
    private static final double THRESHOLD = 2000.0;
    private static final double DISCOUNT_AMOUNT = 200.0;

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public String getDescription() {
        return "滿 2000 折 200";
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return subtotal >= THRESHOLD ? DISCOUNT_AMOUNT : 0.0;
    }
}
