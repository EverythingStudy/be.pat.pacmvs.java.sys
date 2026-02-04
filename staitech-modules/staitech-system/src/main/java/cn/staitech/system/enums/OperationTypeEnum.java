package cn.staitech.system.enums;

/**
 * @author yxy
 */
public enum OperationTypeEnum {
    /**
     * 登录
     */
    LOG_IN_1(1, "登录", "Log In"),
    /**
     * 登出
     */
    LOG_OUT_2(2, "登出", "Log Out"),
    /**
     * 新增用户
     */
    NEW_USER_3(3, "新增用户", "New User"),
    /**
     * 修改用户
     */
    MODIFY_USER_4(4, "修改用户", "Modify User"),
    /**
     * 删除用户
     */
    DELETE_USER_5(5, "删除用户", "Delete User"),
    /**
     * 修改用户状态
     */
    CHANGE_USER_STATUS_6(6, "修改用户状态", "Change User Status"),
    /**
     * 新增角色
     */
    NEW_ROLE_7(7, "新增角色", "New Role"),
    /**
     * 修改角色
     */
    MODIFY_ROLE_8(8, "修改角色", "Modify Role"),
    /**
     * 删除角色
     */
    DELETE_ROLE_9(9, "删除角色", "Delete Role"),
    /**
     * 修改角色状态
     */
    CHANGE_ROLE_STATUS_10(10, "修改角色状态", "Change Role Status"),
    /**
     * 新增机构
     */
    NEW_FACILITY_11(11, "新增机构", "New Facility"),
    /**
     * 修改机构
     */
    MODIFY_FACILITY_12(12, "修改机构", "Modify Facility"),
    /**
     * 删除机构
     */
    DELETE_FACILITY_13(13, "删除机构", "Delete Facility"),
    /**
     * 修改机构状态
     */
    CHANGE_FACILITY_STATUS_14(14, "修改机构状态", "Change Facility Status"),
    /**
     * 新增图像
     */
    NEW_IMAGE_15(15, "新增图像", "New Image"),
    /**
     * 修改图像信息
     */
    MODIFY_IMAGE_INFO_16(16, "修改图像信息", "Modify Image Info."),
    /**
     * 删除图像
     */
    DELETE_IMAGE_17(17, "删除图像", "Delete Image"),
    /**
     * 创建项目
     */
    NEW_PROJECT_18(18, "创建项目", "New Project"),
    /**
     * 删除项目
     */
    DELETE_PROJECT_19(19, "删除项目", "Delete Project"),
    /**
     * 切换项目状态
     */
    CHANGE_PROJECT_STATUS_20(20, "切换项目状态", "Change Project Status"),
    /**
     * 修改项目信息
     */
    MODIFY_PROJECT_INFO_21(21, "修改项目信息", "Modify Project Info."),
    /**
     * 访问
     */
    ENTER_PROJECT_22(22, "访问", "Enter Project"),
    /**
     * 阅片
     */
    VIEWING_23(23, "阅片", "Viewing"),
    /**
     * 新增标注
     */
    NEW_ANNOTATION_24(24, "新增标注", "New Annotation"),
    /**
     * 修改标注
     */
    MODIFY_ANNOTATION_25(25, "修改标注", "Modify Annotation"),
    /**
     * 删除标注
     */
    DELETE_ANNOTATION_26(26, "删除标注", "Delete Annotation"),
    /**
     * 新增测量
     */
    NEW_MEASUREMENT_27(27, "新增测量", "New Measurement"),
    /**
     * 删除测量
     */
    DELETE_MEASUREMENT_28(28, "删除测量", "Delete Measurement"),
    /**
     * 下载
     */
    DOWNLOAD_MEASUREMENT_29(29, "下载", "Download Measurement"),
    /**
     * 截图
     */
    SNAPSHOT_30(30, "截图", "Snapshot"),
    /**
     * 导出日志
     */
    EXPORT_LOGS_31(31, "导出日志", "Export Logs"),
    /**
     * 重置密码
     */
    RESET_PASSWORD_32(32, "重置密码", "Reset Password"),
    /**
     * 修改密码
     */
    MODIFY_PASSWORD_33(33, "修改密码", "Modify Password");
    private final Integer code;
    private final String info;
    private final String infoEn;

    OperationTypeEnum(Integer code, String info, String infoEn) {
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

    public static OperationTypeEnum getLogTypeEnum(Integer code) {
        OperationTypeEnum logTypeEnum = null;
        for (OperationTypeEnum typeEnum : OperationTypeEnum.values()) {
            if (typeEnum.getCode().equals(code)) {
                logTypeEnum = typeEnum;
                break;
            }
        }
        return logTypeEnum;
    }
}
