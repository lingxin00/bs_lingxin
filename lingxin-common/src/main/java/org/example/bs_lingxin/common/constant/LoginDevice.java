package org.example.bs_lingxin.common.constant;

/**
 * 登录端标识（Sa-Token 的 device）
 */
public final class LoginDevice {

    /** 平台管理员：/api/admin/** */
    public static final String ADMIN = "admin";

    /** 商家：/api/merchant/** */
    public static final String MERCHANT = "merchant";

    /** C 端用户：/api/user/**、/api/user-address/** */
    public static final String USER = "user";

    private LoginDevice() {
    }
}
