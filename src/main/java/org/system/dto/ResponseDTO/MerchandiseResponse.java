package org.system.dto.ResponseDTO;

import lombok.Data;
import org.system.model.Merchandise;

@Data
public class MerchandiseResponse {

    private String id;
    private String name;
    private Float price;
    private Integer stock;
    private String description;
    private String category;

    public MerchandiseResponse(Merchandise merchandise) {
        this.id = merchandise.getId();
        this.name = merchandise.getName();
        this.price = merchandise.getPrice();
        this.stock = merchandise.getStock();
        this.description = merchandise.getDescription();
        this.category = merchandise.getCategory();
    }
}
