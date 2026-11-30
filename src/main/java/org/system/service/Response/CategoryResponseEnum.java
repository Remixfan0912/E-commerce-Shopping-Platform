package org.system.service.Response;

import lombok.Getter;

@Getter
public enum CategoryResponseEnum implements ResponseEnum {

    SUCCESSFULLY_FIND_CATEGORY("500", "Successfully find category by ID"),
    SUCCESSFULLY_CREATE_CATEGORY("501", "Successfully created category"),
    SUCCESSFULLY_FIND_BY_PARENT("502", "Successfully find categories by parent ID"),
    SUCCESSFULLY_GET_TREE("503", "Successfully get category tree structure"),

    CATEGORY_PARENT_NOT_FOUND("510", "Parent category does not exist"),
    CATEGORY_NAME_DUPLICATED("511", "Category name already exists");

    private final String rc;
    private final String rm;

    CategoryResponseEnum(String rc, String rm){
        this.rc = rc;
        this.rm = rm;
    }
}
