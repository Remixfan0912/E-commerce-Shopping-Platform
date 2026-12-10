package org.system.pricing.fee;

import org.springframework.stereotype.Component;

@Component
public class ExpressDeliveryFeePolicy implements DeliveryFeePolicy {

    public static final String CODE = "EXPRESS";
    private static final double EXPRESS_FEE = 120.0;

    @Override
    public String getCode() {
        return CODE;
    }

    @Override
    public String getDescription() {
        return "快速到貨（固定運費 $120）";
    }

    @Override
    public double calculateDeliveryFee(double amountAfterDiscount) {
        return EXPRESS_FEE;
    }
}
