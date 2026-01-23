package cn.staitech.system.domain.user.in;

import cn.staitech.common.core.annotation.Excel;
import cn.staitech.common.core.web.domain.BaseEntity;
import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldDBConvert;
import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.enums.GenderEnum;
import cn.staitech.system.enums.OrganizationStatusEnum;
import cn.staitech.system.mapper.SysOrganizationMapper;
import cn.staitech.system.mapper.SysRoleMapper;
import cn.staitech.system.utils.LogFieldConvertConstants;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleCreateTableStatement;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.Map;

@Data
public class UserAddIn extends LogAuditBaseReq {


    /**
     * 角色ID
     */
    @IgnoreLogField
    @ApiModelProperty(value = "角色id")
    private Long roleId;
    /**
     * 机构ID
     */
    @LogFieldDBConvert(mapper = SysOrganizationMapper.class, convertField = LogFieldConvertConstants.ORGANIZATION_NAME)
    @ApiModelProperty(value = "机构id")
    private Long organizationId;

    /**
     * 用户账号
     */
    @ApiModelProperty(value = "用户名称")
    @Excel(name = "用户名称")
    @NotNull(message = "{UserAddIn.userName.notNull}")
    @Length(max = 500,message = "{UserAddIn.userName.length}")
    private String userName;

    /**
     * 用户昵称
     */
    @ApiModelProperty(value = "姓名")
    @Excel(name = "姓名")
    @NotNull(message = "{UserAddIn.nickName.notNull}")
    @Length(max = 500,message = "{UserAddIn.userName.length}")
    private String nickName;

    /**
     * 用户账号
     */
    @ApiModelProperty(value = "部门名称")
    @NotNull(message = "{UserAddIn.dept.notNull}")
    @Length(max=500,message = "{UserAddIn.dept.length}")
    private String dept;

    /**
     * 用户邮箱
     */
    @ApiModelProperty(value = "用户邮箱")
    @Excel(name = "用户邮箱")
    @Email(message = "{UserAddIn.email.email}")
    private String email;

    /**
     * 手机号码
     */
    @ApiModelProperty(value = "手机号码")
    @Excel(name = "手机号码")
    @NotNull(message = "{UserAddIn.phonenumber.notNull}")
    @Length(min = 0,max = 500,message = "{UserAddIn.phonenumber.length}")
    private String phonenumber;

    /**
     * 用户性别
     */
    @ApiModelProperty(value = "用户性别", notes = "0=男,1=女")
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    @NotNull(message = "{UserAddIn.sex.notNull}")
    @LogFieldEnumConvert(enumClass = GenderEnum.class, valueField = LogFieldConvertConstants.CODE, convertField = LogFieldConvertConstants.INFO)
    private String sex;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码")
    private String password;

    @NotNull(message = "{UserAddIn.roleIds.notNull}")
    @ApiModelProperty(value = "角色组")
    @LogFieldDBConvert(mapper = SysRoleMapper.class, convertField = LogFieldConvertConstants.ROLE_NAME)
    private Long[] roleIds;


    /** 搜索值 */
    @IgnoreLogField
    @ApiModelProperty(value = "搜索值")
    private String searchValue;
    @IgnoreLogField
    /** 创建者 */
    @ApiModelProperty(value = "创建者")
    private Long createBy;
    @IgnoreLogField
    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @IgnoreLogField
    /** 更新者 */
    @ApiModelProperty(value = "更新者")
    private Long updateBy;
    @IgnoreLogField
    /** 更新时间 */
    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    @IgnoreLogField
    /** 备注 */
    @Size(min = 0, max = 500, message = "备注长度不能超过500个字符")
    @ApiModelProperty(value = "备注")
    private String remark;
    @IgnoreLogField
    /** 请求参数 */
    // 用法 params.beginTime | params.endTime
    @ApiModelProperty(value = "请求参数")
    private Map<String, Object> params;
}
