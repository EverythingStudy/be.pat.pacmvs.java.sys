package cn.staitech.system.enums;

import org.apache.commons.lang3.StringUtils;

/**
 * @author gjt.
 * @data 2023/5/30 11:14
 */
public enum OrganizationStatusEnum {

    status_0(0L,"启用","normal"),
    status_1(1L,"停用","disabled");

    private Long value;
    private String label;
    private String labelEn;

    OrganizationStatusEnum(long value, String label, String labelEn) {
        this.label = label;
        this.value = value;
        this.labelEn = labelEn;
    }

    public static String getOrganizationByValue(Long value) {

        if (value == null) {
            return StringUtils.EMPTY;
        }
        for (OrganizationStatusEnum item : OrganizationStatusEnum.values()) {
            if (item.value.equals(value)) {
                return item.label;
            }
        }
        return StringUtils.EMPTY;
    }


    public Long value() {
        return value;
    }

    public String label() {
        return label;
    }

    public String getLabelEn() {
        return labelEn;
    }
}
