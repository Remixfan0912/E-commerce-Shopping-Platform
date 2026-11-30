package org.system.dto.ResponseDTO;

import lombok.Data;
import org.system.model.Order;
import org.system.model.Order.STATUS;

import java.time.Instant;

@Data
public class OrderResponse {

    private String id;
    private STATUS status;
    private Instant create_time;
    private String user_id;
    private MerchandiseResponse merchandiseResponse;
    private Integer quantity;

    public OrderResponse(Order order){
        this.id = order.getId();
        this.status = order.getStatus();
        this.create_time = order.getCreate_time();
        this.user_id = order.getUser().getId();
        this.merchandiseResponse = new MerchandiseResponse(order.getMerchandise());
        this.quantity = order.getQuantity();
    }
}
