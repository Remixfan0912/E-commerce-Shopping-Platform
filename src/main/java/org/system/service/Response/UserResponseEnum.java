package org.system.service.Response;

import lombok.Getter;

@Getter
public enum UserResponseEnum implements ResponseEnum {

    // === 認證與登入流程 (保留前端強依賴之特徵碼) ===
    LOGIN_SUCCESS("0", "登入成功"),
    LOGIN_FIRST_TIME("00", "新用戶首次登入"),
    LOGIN_TEMP_PASSWORD("01", "臨時密碼登入，導向更改密碼頁面"),
    LOGIN_PASSWORD_EXPIRED("02", "密碼過期，請修改密碼"),
    LOGIN_FIRST_TIME_WITH_TEMP_PASSWORD("001", "新用戶首次登入，導向更改密碼頁面"),
    TEMP_PASSWORD_RESET_SUCCESS("010", "密碼更新成功"),

    // === 使用者管理與設定 ===
    SUCCESSFULLY_REGISTER("100", "Successfully registered user"),
    SUCCESSFULLY_UPDATE_PASSWORD("101", "Successfully updated password"),
    SUCCESSFULLY_SEND_RESET_EMAIL("102", "Sending password reset email to user"),
    SUCCESSFULLY_LIST_USERS("103", "Successfully get user list"),
    SUCCESSFULLY_DELETE_USER("104", "Successfully deleted user"),
    SUCCESSFULLY_GET_PROFILE("105", "Successfully get user profile"),
    SUCCESSFULLY_UPDATE_PROFILE("106", "Successfully updated user profile"),

    // === 儀表板數據 ===
    SUCCESSFULLY_GET_ADMIN_DASHBOARD("107", "Successfully get admin dashboard stats"),
    SUCCESSFULLY_GET_SELLER_DASHBOARD("108", "Successfully get seller dashboard stats");

    private final String rc;
    private final String rm;

    UserResponseEnum(String rc, String rm){
        this.rc = rc;
        this.rm = rm;
    }
}
