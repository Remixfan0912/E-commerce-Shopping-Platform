package org.system.pricing;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.system.exception.ApiException;
import org.system.pricing.discount.DiscountStrategy;
import org.system.pricing.discount.NoDiscount;
import org.system.pricing.fee.DeliveryFeePolicy;
import org.system.pricing.fee.FreeShippingOverThresholdPolicy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class PricingStrategyResolver {

    private final Map<String, DiscountStrategy> discountStrategies = new LinkedHashMap<>();
    private final Map<String, DeliveryFeePolicy> deliveryFeePolicies = new LinkedHashMap<>();

    @Autowired
    public PricingStrategyResolver(
            List<DiscountStrategy> discountStrategyList,
            List<DeliveryFeePolicy> deliveryFeePolicyList) {
        for (DiscountStrategy strategy : discountStrategyList) {
            discountStrategies.put(strategy.getCode().toUpperCase(Locale.ROOT), strategy);
        }
        for (DeliveryFeePolicy policy : deliveryFeePolicyList) {
            deliveryFeePolicies.put(policy.getCode().toUpperCase(Locale.ROOT), policy);
        }
    }

    public DiscountStrategy resolveDiscount(String discountCode) {
        String key = (discountCode == null || discountCode.isBlank())
                ? NoDiscount.CODE
                : discountCode.trim().toUpperCase(Locale.ROOT);
        DiscountStrategy strategy = discountStrategies.get(key);
        if (strategy == null) {
            throw ApiException.badRequest("不支援的折扣代碼: " + discountCode
                    + "，可用選項: " + String.join(", ", discountStrategies.keySet()));
        }
        return strategy;
    }

    public DeliveryFeePolicy resolveDeliveryFee(String deliveryType) {
        String key = (deliveryType == null || deliveryType.isBlank())
                ? FreeShippingOverThresholdPolicy.CODE
                : deliveryType.trim().toUpperCase(Locale.ROOT);
        DeliveryFeePolicy policy = deliveryFeePolicies.get(key);
        if (policy == null) {
            throw ApiException.badRequest("不支援的運送方式: " + deliveryType
                    + "，可用選項: " + String.join(", ", deliveryFeePolicies.keySet()));
        }
        return policy;
    }

    public Map<String, String> getAvailableDiscounts() {
        Map<String, String> result = new LinkedHashMap<>();
        discountStrategies.forEach((code, strategy) -> result.put(code, strategy.getDescription()));
        return result;
    }

    public Map<String, String> getAvailableDeliveryPolicies() {
        Map<String, String> result = new LinkedHashMap<>();
        deliveryFeePolicies.forEach((code, policy) -> result.put(code, policy.getDescription()));
        return result;
    }
}
