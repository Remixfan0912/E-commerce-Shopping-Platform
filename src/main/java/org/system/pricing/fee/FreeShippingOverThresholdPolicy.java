package org.system.pricing.fee;

import org.springframework.stereotype.Component;

@Component
public class FreeShippingOverThresholdPolicy implements DeliveryFeePolicy {

    public static final String CODE = "FREE_OVER_1000";
    private static final double FREE_SHIPPING_THRESHOLD = 1000.0;
    private static final double BASE_FEE = 60.0;

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public String getDescription() {
        return "滿 1000 免運（未滿收 $60）";
    }

    @Override
    public double calculateDeliveryFee(double amountAfterDiscount) {
        return amountAfterDiscount >= FREE_SHIPPING_THRESHOLD ? 0.0 : BASE_FEE;
    }
}
