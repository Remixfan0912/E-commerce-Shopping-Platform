package org.system.dto.ResponseDTO;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.system.model.Category;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class CategoryResponse {

    private String id;
    private String name;
    private String parent_id;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<CategoryResponse> children;

    public CategoryResponse(Category c){
        this.id = c.getId();
        this.name = c.getName();
        this.parent_id = c.getParent() == null ? null : c.getParent().getId();
        this.children = new ArrayList<>();
    }
}
