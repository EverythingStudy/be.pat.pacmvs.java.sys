package cn.staitech.system.enums;

/**
 * @author gjt.
 * @data 2023/5/30 11:14
 */
public enum AccountStatusEnum {
    status_0(0,"正常","normal"),
    status_1(1,"停用","disabled");

    private final int code;
    private final String info;
    private final String infoEn;

    AccountStatusEnum(int code, String info, String infoEn) {
        this.code = code;
        this.info = info;
        this.infoEn = infoEn;
    }

    public String getInfoEn() {
        return infoEn;
    }

    public int getCode() {
        return code;
    }

    public String getInfo() {
        return info;
    }
}
