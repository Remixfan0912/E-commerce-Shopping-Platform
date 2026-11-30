package org.system.dto.Request;

import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {
    private List<String> cartItemList;
}
