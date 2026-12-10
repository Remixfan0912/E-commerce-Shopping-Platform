package org.system.pricing.calculator;

import org.springframework.stereotype.Component;
import org.system.dto.ResponseDTO.CostBreakdown;
import org.system.model.CartItem;
import org.system.pricing.fee.DeliveryFeePolicy;
import org.system.pricing.discount.DiscountStrategy;

import java.util.List;

@Component
public class DefaultPriceCalculator implements PriceCalculator {

    @Override
    public CostBreakdown calculate(
            List<CartItem> items,
            DiscountStrategy discountStrategy,
            DeliveryFeePolicy deliveryFeePolicy) {

        double subtotal = items.stream()
                .mapToDouble(item -> item.getMerchandise().getPrice() * item.getQuantity())
                .sum();
        subtotal = round2(subtotal);

        double rawDiscount = discountStrategy.calculateDiscount(subtotal);
        double discount = round2(Math.min(subtotal, Math.max(0.0, rawDiscount)));

        double amountAfterDiscount = round2(subtotal - discount);
        double deliveryFee = round2(Math.max(0.0, deliveryFeePolicy.calculateDeliveryFee(amountAfterDiscount)));
        double totalCost = round2(amountAfterDiscount + deliveryFee);

        return CostBreakdown.builder()
                .subtotal(subtotal)
                .discount(discount)
                .discountCode(discountStrategy.getCode())
                .discountDescription(discountStrategy.getDescription())
                .amountAfterDiscount(amountAfterDiscount)
                .deliveryFee(deliveryFee)
                .deliveryType(deliveryFeePolicy.getCode())
                .deliveryDescription(deliveryFeePolicy.getDescription())
                .totalCost(totalCost)
                .build();
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
