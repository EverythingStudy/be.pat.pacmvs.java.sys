package cn.staitech.auth.controller;

import cn.staitech.auth.config.AuthConfigProperties;
import cn.staitech.auth.form.LoginBody;
import cn.staitech.auth.form.RegisterBody;
import cn.staitech.auth.form.out.LoginOut;
import cn.staitech.auth.form.out.PublicKeyGetOut;
import cn.staitech.auth.service.SysLoginService;
import cn.staitech.auth.util.LanguageUtils;
import cn.staitech.auth.util.MessageSource;
import cn.staitech.common.core.domain.R;
import cn.staitech.common.core.utils.JwtUtils;
import cn.staitech.common.core.utils.ServletUtils;
import cn.staitech.common.core.utils.SpringUtils;
import cn.staitech.common.core.utils.StringUtils;
import cn.staitech.common.core.utils.ip.IpUtils;
import cn.staitech.common.security.auth.AuthUtil;
import cn.staitech.common.security.service.TokenService;
import cn.staitech.common.security.utils.SecurityUtils;
import cn.staitech.sft.logaudit.pojo.LogAuditObj;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.sft.logaudit.service.LogAuditService;
import cn.staitech.system.api.model.LoginUser;
import io.swagger.annotations.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Map;

/**
 * token 控制
 *
 * @author staitech
 */
@RestController
@Api(value = "登录/登出", tags = "登录/登出")
public class TokenController {
    private static final Logger log = LoggerFactory.getLogger(TokenController.class);
    @Autowired
    private TokenService tokenService;

    @Autowired
    private SysLoginService sysLoginService;
    @Autowired
    private LogAuditService logAuditService;
    @Resource
    private AuthConfigProperties authConfig;

    @ApiOperation(value = "用户名称密码校验", notes = "用户名称密码校验-gjt")
    @PostMapping("userLoginVerify")
    public R<String> userLoginVerify(@RequestBody LoginBody form, HttpServletRequest request) {
        // 用户登录
        boolean res = sysLoginService.userLoginVerify(form.getUsername(), form.getPassword(), request);
        String language = LanguageUtils.getLanguage(request);
        if (res) {
            return R.ok(MessageSource.M("VERIFICATION_PASSED", language));
        } else {
            return R.fail(MessageSource.M("VERIFICATION_FAILED", language));
        }
    }

    @ApiOperation(value = "登录2.0", notes = "登录-wudi")
    @PostMapping("/login")
    public R<LoginOut> login(@RequestBody LoginBody form, HttpServletRequest request) {
        // 用户登录
        LoginUser userInfo = sysLoginService.login(form.getUsername(), form.getPassword(), request);
        userInfo.setLanguage(form.getLanguage());
        // 获取登录token
        LoginOut resp = new LoginOut();
        Map<String, Object> token = tokenService.createToken(userInfo);
        resp.setAccessToken((String) token.get("access_token"));
        resp.setExpiresIn((Long) token.get("expires_in"));
        resp.setLoginState(userInfo.getSysUser().getLoginStatus());

        LogAuditObj logAuditObj = this.buildLogAuditObj(userInfo, new Date());
        logAuditObj.setOperationTypeId(1);
        logAuditObj.setLogType(1);
        // 入库
        this.logAuditService.save(logAuditObj);

        // 检查密码是否过期
        if (authConfig != null) {
            log.info("检查密码是否过期配置 authConfig:{}", authConfig);
            sysLoginService.checkPasswordExpired(
                    userInfo.getSysUser(),
                    authConfig.getForcePasswordChangePeriod(),
                    resp
            );
        }
        return R.ok(resp);
    }

    private LogAuditObj buildLogAuditObj(LoginUser userInfo, Date logDate) {
        LogAuditObj logAuditObj = new LogAuditObj();
        Long organizationId = userInfo.getSysUser().getOrganizationId();
        if (null != organizationId) {
            logAuditObj.setOrganizationId(organizationId);
        }

        Long userId = userInfo.getSysUser().getUserId();

        logAuditObj.setIp(IpUtils.getIpAddr(ServletUtils.getRequest()));
        logAuditObj.setTraceId(null);

        logAuditObj.setCreateBy(userId);
        logAuditObj.setCreateTime(logDate);
        logAuditObj.setUpdateBy(userId);
        logAuditObj.setUpdateTime(logDate);
        logAuditObj.setDelFlag("0");

        return logAuditObj;
    }

    @DeleteMapping("logout")
    public R<?> logout(HttpServletRequest request) {

        String token = SecurityUtils.getToken(request);
        LoginUser loginUser = tokenService.getLoginUser(request);
        if (StringUtils.isNotEmpty(token)) {
            String username = JwtUtils.getUserName(token);
            // 删除用户缓存记录
            AuthUtil.logoutByToken(token);
            // 记录用户退出日志
            sysLoginService.logout(username);
            // 记录日志
            LogAuditObj logAuditObj = this.buildLogAuditObj(loginUser, new Date());
            logAuditObj.setOperationTypeId(2);
            logAuditObj.setLogType(1);
            // 入库
            this.logAuditService.save(logAuditObj);
        }
        return R.ok();
    }

    @PostMapping("refresh")
    public R<?> refresh(HttpServletRequest request) {

        LoginUser loginUser = tokenService.getLoginUser(request);
        if (StringUtils.isNotNull(loginUser)) {
            // 刷新令牌有效期
            tokenService.refreshToken(loginUser, false);
            return R.ok();
        }
        return R.ok();
    }

    @PostMapping("register")
    public R<?> register(@RequestBody RegisterBody registerBody) {
        // 用户注册
        sysLoginService.register(registerBody.getUsername(), registerBody.getPassword());
        return R.ok();
    }

    @ApiOperation(value = "获得加密公钥", response = PublicKeyGetOut.class, notes = "获得加密公钥-wudi")
    @GetMapping("getPublicKey")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userName", value = "用户名称", required = true, dataType = "String", paramType = "query")})
    public R<PublicKeyGetOut> getPublicKey(@RequestParam("userName") String userName) {

        String pattern = "^[a-zA-Z0-9]+$";
        if (userName.matches(pattern)) {
            return R.ok(sysLoginService.getPublicKey(userName));
        } else {
            return R.fail("USERNAME_ERROR_FORMART");
        }


    }

    @ApiOperation(value = "首页-双语切换")
    @GetMapping("/languageSwitching")
    public R languageSwitching(
            @NotNull(message = "{TokenController.languageSwitching.isnull}") @RequestParam(value = "language") @ApiParam(name = "language", value = "语言类型：英文en-us；中文zh-cn", required = true) String language
    ) {

        LoginUser loginUser = SecurityUtils.getLoginUser();
        loginUser.setLanguage(language);
        if (StringUtils.isNotNull(loginUser)) {
            // 刷新令牌有效期
            tokenService.refreshToken(loginUser, false);
            return R.ok();
        }
        return R.ok();
    }
}
