package org.system.dto.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostBreakdown {
    private double subtotal;
    private double discount;
    private String discountCode;
    private String discountDescription;
    private double amountAfterDiscount;
    private double deliveryFee;
    private String deliveryType;
    private String deliveryDescription;
    private double totalCost;
}
