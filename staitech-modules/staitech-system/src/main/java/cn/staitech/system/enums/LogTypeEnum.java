package cn.staitech.system.enums;

/**
 * @author yxy
 */
public enum LogTypeEnum {
    /**
     * 1-系统；
     */
    SYSTEM(1, "系统", "System"),
    /**
     * 2-项目
     */
    PROJECT(2, "项目", "Project");

    private final Integer code;
    private final String info;
    private final String infoEn;

    LogTypeEnum(Integer code, String info, String infoEn) {
        this.code = code;
        this.info = info;
        this.infoEn = infoEn;
    }

    public String getInfoEn() {
        return infoEn;
    }

    public Integer getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }

    public static LogTypeEnum getLogTypeEnum(Integer code) {
        LogTypeEnum logTypeEnum = null;
        for (LogTypeEnum typeEnum : LogTypeEnum.values()) {
            if (typeEnum.getCode().equals(code)) {
                logTypeEnum = typeEnum;
                break;
            }
        }
        return logTypeEnum;
    }
}
