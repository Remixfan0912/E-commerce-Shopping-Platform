package org.system.pricing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.system.dto.ResponseDTO.CostBreakdown;
import org.system.exception.ApiException;
import org.system.model.CartItem;
import org.system.model.Merchandise;
import org.system.pricing.calculator.DefaultPriceCalculator;
import org.system.pricing.calculator.PriceCalculator;
import org.system.pricing.discount.NoDiscount;
import org.system.pricing.discount.PercentageDiscount;
import org.system.pricing.discount.ThresholdDiscount;
import org.system.pricing.fee.ExpressDeliveryFeePolicy;
import org.system.pricing.fee.FreeShippingOverThresholdPolicy;
import org.system.pricing.fee.StandardDeliveryFeePolicy;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingCalculatorTest {

    private PriceCalculator calculator;
    private PricingStrategyResolver resolver;

    @BeforeEach
    void setUp() {
        calculator = new DefaultPriceCalculator();
        resolver = new PricingStrategyResolver(
                List.of(new NoDiscount(), new PercentageDiscount(), new ThresholdDiscount()),
                List.of(new FreeShippingOverThresholdPolicy(), new StandardDeliveryFeePolicy(), new ExpressDeliveryFeePolicy())
        );
    }

    private CartItem item(float price, int quantity) {
        Merchandise m = new Merchandise();
        m.setPrice(price);
        CartItem ci = new CartItem();
        ci.setMerchandise(m);
        ci.setQuantity(quantity);
        return ci;
    }

    @Test
    void testUnderFreeShippingThresholdWithNoDiscount() {
        // 350 * 2 = 700 (< 1000 -> delivery fee 60)
        CostBreakdown result = calculator.calculate(
                List.of(item(350f, 2)),
                resolver.resolveDiscount(null),
                resolver.resolveDeliveryFee(null)
        );

        assertEquals(700.0, result.getSubtotal());
        assertEquals(0.0, result.getDiscount());
        assertEquals(700.0, result.getAmountAfterDiscount());
        assertEquals(60.0, result.getDeliveryFee());
        assertEquals(760.0, result.getTotalCost());
    }

    @Test
    void testThresholdDiscountAndFreeShipping() {
        // 2490 * 1 = 2490 (>= 2000 -> -200 = 2290, >= 1000 -> free shipping 0)
        CostBreakdown result = calculator.calculate(
                List.of(item(2490f, 1)),
                resolver.resolveDiscount("THRESHOLD_2000"),
                resolver.resolveDeliveryFee("FREE_OVER_1000")
        );

        assertEquals(2490.0, result.getSubtotal());
        assertEquals(200.0, result.getDiscount());
        assertEquals(2290.0, result.getAmountAfterDiscount());
        assertEquals(0.0, result.getDeliveryFee());
        assertEquals(2290.0, result.getTotalCost());
    }

    @Test
    void testPercentageDiscountDropsBelowFreeShippingThreshold() {
        // 1050 * 1 = 1050, 10% off = 105 -> afterDiscount = 945 (< 1000 -> delivery fee 60)
        CostBreakdown result = calculator.calculate(
                List.of(item(1050f, 1)),
                resolver.resolveDiscount("PERCENT_10"),
                resolver.resolveDeliveryFee("FREE_OVER_1000")
        );

        assertEquals(1050.0, result.getSubtotal());
        assertEquals(105.0, result.getDiscount());
        assertEquals(945.0, result.getAmountAfterDiscount());
        assertEquals(60.0, result.getDeliveryFee());
        assertEquals(1005.0, result.getTotalCost());
    }

    @Test
    void testExpressDeliveryFee() {
        // 1290 * 2 = 2580, no discount, express delivery 120 -> 2700
        CostBreakdown result = calculator.calculate(
                List.of(item(1290f, 2)),
                resolver.resolveDiscount("NONE"),
                resolver.resolveDeliveryFee("EXPRESS")
        );

        assertEquals(2580.0, result.getSubtotal());
        assertEquals(0.0, result.getDiscount());
        assertEquals(120.0, result.getDeliveryFee());
        assertEquals(2700.0, result.getTotalCost());
    }

    @Test
    void testUnknownCodeThrowsBadRequest() {
        assertThrows(ApiException.class, () -> resolver.resolveDiscount("INVALID_CODE"));
        assertThrows(ApiException.class, () -> resolver.resolveDeliveryFee("TELEPORT"));
    }
}
