package org.system.util;

import org.mindrot.jbcrypt.BCrypt;

public class BcryptUtil {

    public static String genHashedPassword(String password){
        int costFactor = 12;
        String salt = BCrypt.gensalt(costFactor);
        return BCrypt.hashpw(password, salt);
    }

    public static boolean verify(String insertPassword, String... hashedPassword){
        for (String hp : hashedPassword){
            if (hp == null) continue;
            if (BCrypt.checkpw(insertPassword, hp)){
                return true;
            }
        }
        return false;
    }
}
