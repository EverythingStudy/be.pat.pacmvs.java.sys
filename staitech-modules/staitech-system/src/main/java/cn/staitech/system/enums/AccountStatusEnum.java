package cn.staitech.system.enums;

/**
 * @author gjt.
 * @data 2023/5/30 11:14
 */
public enum AccountStatusEnum {
    status_0("0","正常","normal"),
    status_1("1","停用","disabled");

    private final String code;
    private final String info;
    private final String infoEn;

    AccountStatusEnum(String code, String info, String infoEn) {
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
}
