package cn.staitech.auth.service;

import cn.staitech.auth.config.AuthConfigProperties;
import cn.staitech.common.redis.service.RedisService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Service
public class LoginAttemptService {

    /**
     * Redis中登录失败次数的前缀
     */
    public static final String LOGIN_FAIL_COUNT_PREFIX = "login_fail_count:";

    /**
     * 账户锁定标识Redis前缀
     */
    public static final String ACCOUNT_LOCKED_PREFIX = "account_locked:";

    @Resource
    private RedisService redisService;

    @Resource
    private AuthConfigProperties authConfigProperties;

    /**
     * 增加登录失败次数
     * @param username 用户名
     * @return 当前失败次数
     */
    public int incrementFailCount(String username) {
        String key = LOGIN_FAIL_COUNT_PREFIX + username;
        Integer count = redisService.getCacheObject(key);
        if (count == null) {
            count = 0;
        }
        count++;
        redisService.setCacheObject(key, count, 24L, TimeUnit.HOURS);
        return count;
    }

    /**
     * 获取登录失败次数
     * @param username 用户名
     * @return 失败次数
     */
    public int getFailCount(String username) {
        String key = LOGIN_FAIL_COUNT_PREFIX + username;
        Integer count = redisService.getCacheObject(key);
        return count == null ? 0 : count;
    }

    /**
     * 重置登录失败次数
     * @param username 用户名
     */
    public void resetFailCount(String username) {
        String key = LOGIN_FAIL_COUNT_PREFIX + username;
        redisService.deleteObject(key);
    }

    /**
     * 检查账户是否被锁定
     * @param username 用户名
     * @return true-已锁定，false-未锁定
     */
    public boolean isAccountLocked(String username) {
        String lockKey = ACCOUNT_LOCKED_PREFIX + username;
        Boolean locked = redisService.getCacheObject(lockKey);
        return locked != null && locked;
    }

    /**
     * 锁定账户
     * @param username 用户名
     */
    public void lockAccount(String username) {
        String lockKey = ACCOUNT_LOCKED_PREFIX + username;
        redisService.setCacheObject(lockKey, true);
    }

    /**
     * 解锁账户
     * @param username 用户名
     */
    public void unlockAccount(String username) {
        String lockKey = ACCOUNT_LOCKED_PREFIX + username;
        redisService.deleteObject(lockKey);
        resetFailCount(username);
    }

    /**
     * 获取剩余尝试次数
     * @param username 用户名
     * @return 剩余次数
     */
    public int getRemainingAttempts(String username) {
        int failCount = getFailCount(username);
        int maxRetryTimes = authConfigProperties.getPasswordRetryTimes();
        int remaining = maxRetryTimes - failCount;
        return Math.max(0, remaining);
    }

    /**
     * 获取最大重试次数
     * @return 最大重试次数
     */
    public int getMaxRetryTimes() {
        return authConfigProperties.getPasswordRetryTimes();
    }
}
