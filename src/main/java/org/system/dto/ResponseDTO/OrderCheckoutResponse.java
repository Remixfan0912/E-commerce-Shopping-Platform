package org.system.dto.ResponseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCheckoutResponse {
    private List<OrderResponse> orders;
    private CostBreakdown costBreakdown;
}
