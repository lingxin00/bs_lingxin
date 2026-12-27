package org.example.bs_lingxin.framework.config.saTokenConfig;

import org.example.bs_lingxin.common.enums.ResultCode;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.example.bs_lingxin.common.constant.LoginDevice;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 采用sa-token，
 * 登录拦截器 + 多端身份隔离
 * */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(_ -> {
                    // 1. 校验登录：没带 token / token 失效直接抛 NotLoginException
                    StpUtil.checkLogin();
                    // 2. 校验端：token 里的 device 必须和请求路径前缀对应的端一致
                    checkDevice(SaHolder.getRequest().getRequestPath());
                }))
                .addPathPatterns("/**")         //拦截对象为/下的所有接口
                // 放行免登录接口：管理员登录、用户登录、用户注册、商家登录
                .excludePathPatterns("/api/admin/login",
                                     "/api/user/login",
                                     "/api/user/register",
                                     "/api/merchant/login",
                                     "/upload/**");
    }

    /**
     * 按路径前缀校验登录端
     */
    private void checkDevice(String path) {
        if (path == null) {
            return;
        }
        String device = StpUtil.getLoginDeviceType();

        if (path.startsWith("/api/admin/") && !LoginDevice.ADMIN.equals(device)) {
            throw new BusinessException(ResultCode.LOGIN_DEVICE_MISMATCH);
        }

        if (path.startsWith("/api/merchant/")) {
            boolean selfService = isOneOf(path, "/api/merchant/info", "/api/merchant/profile", "/api/merchant/logout");
            requireDevice(device, selfService ? LoginDevice.MERCHANT : LoginDevice.ADMIN);
        }

        if (path.startsWith("/api/user/")) {
            boolean selfService = isOneOf(path, "/api/user/info", "/api/user/profile");
            requireDevice(device, selfService ? LoginDevice.USER : LoginDevice.ADMIN);
        }

        if (path.startsWith("/api/user-address/")) {
            requireDevice(device, LoginDevice.USER);
        }
    }


    /**
     *  判断放行路径
     */
    private boolean isOneOf(String path, String... candidates) {
        for (String candidate : candidates) {
            if (candidate.equals(path)) {
                return true;
            }
        }
        return false;
    }

    /**
     *  登录身份判断
     */
    private void requireDevice(String device, String expected) {
        if (!expected.equals(device)) {
            throw new BusinessException(ResultCode.LOGIN_DEVICE_MISMATCH);
        }
    }
}
