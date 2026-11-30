package org.system.service.Response;

import lombok.Getter;

@Getter
public enum MerchandiseResponseEnum implements ResponseEnum {

    SUCCESSFULLY_PUBLISH("300", "Successfully published merchandise"),
    SUCCESSFULLY_FIND_BY_CATEGORY("301", "Successfully find merchandise by category"),
    SUCCESSFULLY_DELETE("302", "Successfully deleted merchandise"),
    SUCCESSFULLY_UPDATE("303", "Successfully updated merchandise"),

    MERCHANDISE_OUT_OF_STOCK("310", "Merchandise is out of stock"),
    FAILED_TO_DELETE("311", "Failed to delete merchandise"),
    FAILED_TO_UPDATE("312", "Failed to update merchandise");

    private final String rc;
    private final String rm;

    MerchandiseResponseEnum(String rc, String rm){
        this.rc = rc;
        this.rm = rm;
    }
}
