package org.system.pricing.discount;

/**
 * 折扣計算策略介面（Strategy Pattern）
 */
public interface DiscountStrategy {

    String getCode();
    String getDescription();
    double calculateDiscount(double subtotal);
}
