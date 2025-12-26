package cn.staitech.common.security.interceptor;

import cn.staitech.common.core.constant.SecurityConstants;
import cn.staitech.common.core.context.SecurityContextHolder;
import cn.staitech.common.core.utils.ServletUtils;
import cn.staitech.common.core.utils.StringUtils;
import cn.staitech.common.security.auth.AuthUtil;
import cn.staitech.common.security.utils.SecurityUtils;
import cn.staitech.system.api.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.AsyncHandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.UUID;

/**
 * 自定义请求头拦截器，将Header数据封装到线程变量中方便获取
 * 注意：此拦截器会同时验证当前用户有效期自动刷新有效期
 *
 * @author staitech
 */
@Slf4j
public class HeaderInterceptor implements AsyncHandlerInterceptor {
    /**
     * trace_id
     */
    private static final String TRACE_ID = "trace_id";
    /**
     * user_id
     */
    private static final String USER_ID = "user_id";
    /**
     * organization_id
     */
    private static final String ORGANIZATION_ID = "organization_id";
    /**
     * ip
     */
    private static final String IP = "ip";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        SecurityContextHolder.setUserId(ServletUtils.getHeader(request, SecurityConstants.DETAILS_USER_ID));
        SecurityContextHolder.setUserName(ServletUtils.getHeader(request, SecurityConstants.DETAILS_USERNAME));
        SecurityContextHolder.setUserKey(ServletUtils.getHeader(request, SecurityConstants.USER_KEY));

        String token = SecurityUtils.getToken();
        if (StringUtils.isNotEmpty(token)) {
            LoginUser loginUser = AuthUtil.getLoginUser(token);
            if (StringUtils.isNotNull(loginUser)) {
                AuthUtil.verifyLoginUserExpire(loginUser);
                SecurityContextHolder.set(SecurityConstants.LOGIN_USER, loginUser);

                log.info("开始设置MDC");
                // 日志稽查
                MDC.put(TRACE_ID, UUID.randomUUID().toString());
                MDC.put(USER_ID, loginUser.getUserid().toString());
                Long organizationId = loginUser.getSysUser().getOrganizationId();
                if (organizationId != null) {
                    MDC.put(ORGANIZATION_ID, organizationId.toString());
                }
                MDC.put(IP, loginUser.getIpaddr());
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        SecurityContextHolder.remove();
        // 日志稽查
        log.info("开始清空MDC");
        MDC.remove(TRACE_ID);
        MDC.remove(USER_ID);
        MDC.remove(ORGANIZATION_ID);
        MDC.remove(IP);
    }
}
