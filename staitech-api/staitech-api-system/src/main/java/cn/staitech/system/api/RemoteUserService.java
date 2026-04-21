package cn.staitech.system.api;

import cn.staitech.sft.logaudit.annotation.EncryptResponse;
import cn.staitech.system.api.domain.biz.ChangeStatusIn;
import cn.staitech.system.api.domain.biz.UserQeuryOut;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import cn.staitech.common.core.constant.SecurityConstants;
import cn.staitech.common.core.constant.ServiceNameConstants;
import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.domain.SysUser;
import cn.staitech.system.api.factory.RemoteUserFallbackFactory;
import cn.staitech.system.api.model.LoginUser;
import cn.staitech.system.api.model.OrganizationAuthorization;
import cn.staitech.system.api.model.OrganizationRes;
import java.util.List;

/**
 * 用户服务
 * 
 * @author staitech
 */
@FeignClient(contextId = "remoteUserService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteUserFallbackFactory.class)
public interface RemoteUserService
{
    /**
     * 通过用户名查询用户信息
     *
     * @param username 用户名
     * @param source 请求来源
     * @return 结果
     */
    @GetMapping("/user/info/{username}")
    public R<LoginUser> getUserInfo(@PathVariable("username") String username, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);



    @PostMapping("/user/query")
    R<List<SysUser>> query(@RequestBody SysUser SysUser);


    /**
     * 注册用户信息
     *
     * @param sysUser 用户信息
     * @param source 请求来源
     * @return 结果
     */
    @PostMapping("/user/register")
    public R<Boolean> registerUserInfo(@RequestBody SysUser sysUser, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
    
    /**
     * 注册用户信息
     *
     * @param source 请求来源
     * @return 结果
     */
    @GetMapping("/user/selectByOrganizationId")
    public R<OrganizationAuthorization> selectByOrganizationId(@RequestParam("organizationId") String organizationId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
    
    @GetMapping("/user/getOrganizationById")
    public R<OrganizationRes> getOrganizationById(@RequestParam("organizationId") String organizationId, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PutMapping("/user/changeStatus")
    public R changeStatus(@RequestBody ChangeStatusIn req) ;

    @PutMapping("/user/updateLoginFailInfo")
    R updateUserLoginFailInfo(@RequestParam("username") String username,
                                     @RequestParam("failCount") int failCount,
                                     @RequestParam("maxRetryTimes") int maxRetryTimes);
    @GetMapping(value = {"/user/{userId}"})
    @EncryptResponse
    R<UserQeuryOut> getInfo(@PathVariable(value = "userId", required = false) Long userId);
}
