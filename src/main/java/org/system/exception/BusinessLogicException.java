package org.system.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.system.exception.enums.BusinessLogicErrorCode;

@Getter
public class BusinessLogicException extends RuntimeException{
    private final BusinessLogicErrorCode businessLogicErrorCode;

    public static BusinessLogicException of(BusinessLogicErrorCode businessLogicErrorCode){
        return new BusinessLogicException(businessLogicErrorCode);
    }

    public BusinessLogicException(BusinessLogicErrorCode businessLogicErrorCode){
        this.businessLogicErrorCode = businessLogicErrorCode;
    }

}
