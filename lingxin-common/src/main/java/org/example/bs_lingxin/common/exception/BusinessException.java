package org.example.bs_lingxin.common.exception;

import lombok.Getter;
import org.example.bs_lingxin.common.enums.ResultCode;
/**
 * 自定义异常类
 * */
@Getter
public class BusinessException extends RuntimeException{
    private final Integer code;

    public BusinessException(String message, Integer code) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        super(message);
        this.code=500;
    }

    /** 直接传状态码枚举，code 和默认提示信息都从枚举里取 */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    /** 传状态码枚举，但覆盖提示信息 */
    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }
}
