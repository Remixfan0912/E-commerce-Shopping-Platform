package org.system.pricing.fee;

import org.springframework.stereotype.Component;

@Component
public class StandardDeliveryFeePolicy implements DeliveryFeePolicy {

    public static final String CODE = "STANDARD";
    private static final double FLAT_FEE = 60.0;

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public String getDescription() {
        return "一般宅配（固定運費 $60）";
    }

    @Override
    public double calculateDeliveryFee(double amountAfterDiscount) {
        return FLAT_FEE;
    }
}
