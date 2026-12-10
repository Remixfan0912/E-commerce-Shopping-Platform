package org.system.pricing.discount;

import org.springframework.stereotype.Component;

@Component
public class NoDiscount implements DiscountStrategy {

    public static final String CODE = "NONE";

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public String getDescription() {
        return "無折扣";
    }

    @Override
    public double calculateDiscount(double subtotal) {
        return 0.0;
    }
}
