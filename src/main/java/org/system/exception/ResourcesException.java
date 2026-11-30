package org.system.exception;

import lombok.Getter;
import lombok.Setter;
import org.system.exception.enums.ResourceErrorCode;

@Getter
public class ResourcesException extends RuntimeException{

    private final ResourceErrorCode resourceErrorCode;

    public static ResourcesException of(ResourceErrorCode resourceErrorCode){
        return new ResourcesException(resourceErrorCode);
    }

    public ResourcesException(ResourceErrorCode resourceErrorCode){
        this.resourceErrorCode = resourceErrorCode;
    }

}

