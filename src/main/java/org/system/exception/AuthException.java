package org.system.exception;

import lombok.Getter;
import lombok.Setter;
import org.system.exception.enums.AuthErrorCode;

@Getter
public class AuthException extends RuntimeException{

    private final AuthErrorCode authErrorCode;

    public static AuthException of(AuthErrorCode authErrorCode){
        return new AuthException(authErrorCode);
    }

    public AuthException(AuthErrorCode authErrorCode){
        this.authErrorCode = authErrorCode;
    }

}
