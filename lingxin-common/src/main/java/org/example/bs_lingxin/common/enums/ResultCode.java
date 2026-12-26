package org.example.bs_lingxin.common.enums;

import lombok.Getter;

/**
 * 全局统一状态码与提示文案。
 * 业务代码抛异常时统一使用：throw new BusinessException(ResultCode.XXX);
 * 需要补充具体上下文时：throw new BusinessException(ResultCode.XXX, "具体说明");
 */
@Getter
public enum ResultCode {

    /* ==================== 2xx 成功 ==================== */
    SUCCESS(200, "操作成功"),

    /* ==================== 4xx 通用客户端错误 ==================== */
    BAD_REQUEST(400, "请求参数不正确"),
    UNAUTHORIZED(401, "账号未登录或登录已过期"),
    FORBIDDEN(403, "没有该操作权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不正确"),
    LOCKED(423, "请求失败，请稍后重试"),
    TOO_MANY_REQUESTS(429, "操作过于频繁，请稍后再试"),

    /* ==================== 400 参数与格式校验 ==================== */
    PAGE_INVALID(400, "页码必须大于 0"),
    PAGE_SIZE_INVALID(400, "每页条数必须大于 0"),
    PAGE_TOO_LARGE(400, "查询页码过大，请增加筛选条件缩小数据范围"),
    ID_INVALID(400, "ID 参数不正确"),
    PARAM_REQUIRED(400, "必填参数不能为空"),
    STATUS_INVALID(400, "状态值不合法，仅支持 1（正常）或 0（封禁）"),
    BANK_BRANCH_REQUIRED(400, "请填写开户行名称"),
    FILE_EMPTY(400, "上传文件不能为空"),
    FILE_TYPE_UNSUPPORTED(400, "不支持的文件格式"),
    FILE_TOO_LARGE(400, "文件大小不能超过 5MB"),
    FILE_PATH_INVALID(400, "非法文件路径"),

    /* ==================== 401 / 403 登录与权限 ==================== */
    ACCOUNT_OR_PASSWORD_ERROR(401, "账号或密码错误"),
    PASSWORD_REQUIRED(400, "密码不能为空"),
    ACCOUNT_DISABLED(403, "账号已被封禁，无法登录"),
    LOGIN_DEVICE_MISMATCH(403, "当前登录身份无权访问该接口"),
    FILE_ACCESS_DENIED(403, "无权访问该文件"),

    /* ==================== 400 业务冲突与状态限制 ==================== */
    USERNAME_EXISTS(400, "用户名已存在"),
    PHONE_EXISTS(400, "手机号已被注册"),
    EMAIL_EXISTS(400, "邮箱已被占用"),
    ACCOUNT_EXISTS(400, "账号已存在"),
    CATEGORY_EXISTS(400, "该商品分类已存在"),
    CART_EMPTY(400, "购物车为空，请先添加商品"),
    AFTER_SALE_STATE_INVALID(400, "当前售后单状态不允许该操作"),
    AFTER_SALE_REFUND_ONLY(400, "仅退款的售后单无需签收商品"),
    AFTER_SALE_ALREADY_SIGNED(400, "该售后单已签收，请勿重复操作"),

    /* ==================== 404 数据不存在 ==================== */
    DATA_NOT_FOUND(404, "数据不存在或已被删除"),
    DATA_EMPTY(404, "暂无符合条件的数据"),
    USER_NOT_FOUND(404, "用户不存在"),
    ADMIN_NOT_FOUND(404, "管理员不存在"),
    ROLE_NOT_FOUND(404, "角色不存在"),
    MERCHANT_NOT_FOUND(404, "商家不存在"),
    ADDRESS_NOT_FOUND(404, "收货地址不存在"),
    DEFAULT_ADDRESS_NOT_FOUND(404, "默认收货地址不存在"),
    CATEGORY_NOT_FOUND(404, "商品分类不存在"),
    CATEGORY_EMPTY(404, "该父分类下暂无子分类数据"),
    PRODUCT_NOT_FOUND(404, "商品不存在"),
    ORDER_ITEM_NOT_FOUND(404, "订单项不存在"),
    PARENT_REVIEW_NOT_FOUND(404, "被追评的评价不存在"),
    AFTER_SALE_NOT_FOUND(404, "售后单不存在"),
    FILE_NOT_FOUND(404, "文件不存在"),
    FILE_LOST(404, "文件已丢失，无法读取"),

    /* ==================== 5xx 服务端与数据库操作失败 ==================== */
    INTERNAL_SERVER_ERROR(500, "系统异常"),
    DATA_QUERY_FAILED(500, "数据查询失败，请稍后重试"),
    DATA_WRITE_FAILED(500, "数据保存失败，请稍后重试"),
    DATA_DELETE_FAILED(500, "数据删除失败，请稍后重试"),
    OPERATION_FAILED(500, "操作失败，请稍后重试"),
    FILE_UPLOAD_FAILED(500, "文件上传失败，请稍后重试"),
    FILE_PREVIEW_FAILED(500, "文件预览失败，请稍后重试"),
    NOT_IMPLEMENTED(501, "功能未实现/未开启"),
    BAD_CONFIGURATION(502, "错误的配置项"),

    /* ==================== 9xx 项目自定义业务码 ==================== */
    REPEAT_REQUEST(900, "重复请求"),
    DEMO_MODE(901, "演示模式，禁止写操作"),
    UNKNOWN(999, "未知错误");

    /** 状态码 */
    private final int code;

    /** 提示信息 */
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 根据状态码反查枚举，找不到返回 null。
     */
    public static ResultCode of(Integer code) {
        if (code == null) {
            return null;
        }
        int value = code;
        for (ResultCode resultCode : values()) {
            if (resultCode.code == value) {
                return resultCode;
            }
        }
        return null;
    }

    /**
     * 判断是否为成功状态码。
     */
    public static boolean isSuccess(Integer code) {
        return code != null && code == SUCCESS.code;
    }
}
