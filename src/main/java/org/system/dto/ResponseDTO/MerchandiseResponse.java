package org.system.dto.ResponseDTO;

import lombok.Data;
import org.system.model.Merchandise;

@Data
public class MerchandiseResponse {

    private String id;
    private String name;
    private UserResponse owner;
    private Float price;
    private Integer stock;
    private String description;
    private String category_id;

    public MerchandiseResponse(Merchandise merchandise){
        this.id = merchandise.getId();
        this.name = merchandise.getName();
        this.owner = new UserResponse(merchandise.getOwner());
        this.price = merchandise.getPrice();
        this.stock = merchandise.getStock();
        this.description = merchandise.getDescription();
        this.category_id = merchandise.getCategory() == null ? null : merchandise.getCategory().getId();
    }
}
