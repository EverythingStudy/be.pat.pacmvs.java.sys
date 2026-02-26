package cn.staitech.system.enums;

public enum GenderEnum {


    male("0", "男", "Male"),
    woman("1", "女", "Female");

    private final String code;
    private final String info;
    private final String infoEn;

    GenderEnum(String code, String info, String infoEn) {
        this.code = code;
        this.info = info;
        this.infoEn = infoEn;
    }

    public String getInfoEn() {
        return infoEn;
    }

    public String getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }

    public static GenderEnum getLogTypeEnum(Integer code) {
        GenderEnum typeEnum_ = null;
        for (GenderEnum typeEnum : GenderEnum.values()) {
            if (typeEnum.getCode().equals(code)) {
                typeEnum_ = typeEnum;
                break;
            }
        }
        return typeEnum_;
    }
}
