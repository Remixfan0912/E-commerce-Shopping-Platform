package org.system.dto.ResponseDTO;

import lombok.Data;
import org.system.model.User;

@Data
public class UserResponse {

    private String id;
    private String account;
    private String username;

    public UserResponse(User user){
        this.id = user.getId();
        this.account = user.getAccount();
        this.username = user.getNickname();
    }

}
