package cn.staitech.system.api;

public enum AccountLockReason {
    
    /**
     * 密码错误次数过多
     */
    PASSWORD_RETRY_EXCEEDED("PASSWORD_RETRY_EXCEEDED", "密码错误次数过多"),
    
    /**
     * 管理员手动禁用
     */
    ADMIN_DISABLED("ADMIN_DISABLED", "管理员手动禁用");
    
    private final String code;
    private final String message;
    
    AccountLockReason(String code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
}
