package org.system.dto.Request;

import lombok.Data;

@Data
public class CategoryRequest {

    private String name;
    private String parent_id;

}
