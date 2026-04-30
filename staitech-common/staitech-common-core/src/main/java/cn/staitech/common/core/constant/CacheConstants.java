package cn.staitech.common.core.constant;

/**
 * 缓存的key 常量
 * 
 * @author staitech
 */
public class CacheConstants
{
    /**
     * 缓存有效期，默认30（分钟）
     */
    public final static long EXPIRATION = 30;

    /**
     * 缓存刷新时间，默认15（分钟）
     */
    public final static long REFRESH_TIME = 15;

    /**
     * 权限缓存前缀
     */
    public final static String LOGIN_TOKEN_KEY = "login_tokens:";
}
