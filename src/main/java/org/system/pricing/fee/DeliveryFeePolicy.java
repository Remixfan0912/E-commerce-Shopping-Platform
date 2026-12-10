package org.system.pricing.fee;

public interface DeliveryFeePolicy {

    String getCode();
    String getDescription();
    double calculateDeliveryFee(double amountAfterDiscount);
}
