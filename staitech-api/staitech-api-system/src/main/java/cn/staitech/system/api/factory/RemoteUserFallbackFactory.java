package cn.staitech.system.api.factory;

import cn.staitech.system.api.domain.biz.ChangeStatusIn;
import cn.staitech.system.api.domain.biz.UserQeuryOut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.RemoteUserService;
import cn.staitech.system.api.domain.SysUser;
import cn.staitech.system.api.model.LoginUser;
import cn.staitech.system.api.model.OrganizationAuthorization;
import cn.staitech.system.api.model.OrganizationRes;

import java.util.List;

/**
 * 用户服务降级处理
 * 
 * @author staitech
 */
@Component
public class RemoteUserFallbackFactory implements FallbackFactory<RemoteUserService>
{
    private static final Logger log = LoggerFactory.getLogger(RemoteUserFallbackFactory.class);

    @Override
    public RemoteUserService create(Throwable throwable)
    {
        log.error("用户服务调用失败:{}", throwable.getMessage());
        return new RemoteUserService()
        {
            @Override
            public R<LoginUser> getUserInfo(String username, String source)
            {
                return R.fail("获取用户失败:" + throwable.getMessage());
            }

            @Override
            public R<List<SysUser>> query(SysUser SysUser) {
                return R.fail("获取用户列表失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> registerUserInfo(SysUser sysUser, String source)
            {
                return R.fail("注册用户失败:" + throwable.getMessage());
            }

			@Override
			public R<OrganizationAuthorization> selectByOrganizationId(String organizationId, String source) {
				return R.fail("获取机构失败:" + throwable.getMessage());
			}

			@Override
			public R<OrganizationRes> getOrganizationById(String organizationId, String source) {
				return R.fail("获取机构失败:" + throwable.getMessage());
			}

            @Override
            public R changeStatus(ChangeStatusIn req) {
                return R.fail("修改用户状态:" + throwable.getMessage());
            }

            @Override
            public R updateUserLoginFailInfo(String username, int failCount, int maxRetryTimes) {
                log.error("更新用户登录失败信息降级: username={}, failCount={}", username, failCount);
                return R.fail("更新用户登录失败:" + throwable.getMessage());
            }

            @Override
            public R<UserQeuryOut> getInfo(Long userId) {
                log.error("获取用户信息降级: userId={}", userId);
                return R.fail("获取用户失败:" + throwable.getMessage());
            }
        };
    }
}
