package cn.staitech.system.utils;

import java.io.UnsupportedEncodingException;

public class StringValidator {
    
    /**
     * 校验字符串是否超过数据库字符限制
     * 适用于：MySQL/PostgreSQL/SQL Server 的 VARCHAR(n)
     */
    public static boolean isValidForVarchar(String str, int maxLength) {
        if (str == null) return true;
        // 按字符数判断（中英文都算1个字符）
        return str.length() <= maxLength;
    }
    
    /**
     * Oracle 专用：按字节长度校验（默认字节语义）
     */
    public static boolean isValidForOracleVarchar(String str, int maxBytes, String charset) {
        if (str == null) return true;
        try {
            return str.getBytes(charset).length <= maxBytes;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

}