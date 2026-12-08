package org.system.dto.Request;

import lombok.Data;

@Data
public class MerchandiseUpdateInfoRequest {
    private String name;
    private Float price;
    private Integer stock;
    private String description;
    private String category;
}
