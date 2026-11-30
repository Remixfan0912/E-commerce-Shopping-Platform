package org.system.dto.Request;

import lombok.Data;

@Data
public class CreateMerchandiseRequest {

    private String name;
    private float price;
    private int stock;
    private String description;
    private String category_id;

}

