package cn.staitech.auth.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "auth-config")
public class AuthConfigProperties {
    
    /**
     * 密码重试次数（默认5次）
     */
    private Integer passwordRetryTimes = 5;
    
    /**
     * 强制密码修改期限（天，默认90天）
     */
    private Integer forcePasswordChangePeriod = 90;
}
