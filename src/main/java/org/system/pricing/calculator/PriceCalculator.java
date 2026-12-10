package org.system.pricing.calculator;

import org.system.dto.ResponseDTO.CostBreakdown;
import org.system.model.CartItem;
import org.system.pricing.fee.DeliveryFeePolicy;
import org.system.pricing.discount.DiscountStrategy;

import java.util.List;

public interface PriceCalculator {

    CostBreakdown calculate(
            List<CartItem> items,
            DiscountStrategy discountStrategy,
            DeliveryFeePolicy deliveryFeePolicy
    );
}
