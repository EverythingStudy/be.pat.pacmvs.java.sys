package cn.staitech.system.api.domain;

import cn.staitech.common.core.annotation.Excel;
import cn.staitech.common.core.web.domain.BaseEntity;
import cn.staitech.common.core.xss.Xss;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

@TableName("sys_user")
public class SysUser extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 用户ID */
    @ApiModelProperty(value = "用户ID")
    @Excel(name = "用户序号", cellType = Excel.ColumnType.NUMERIC, prompt = "用户编号")
    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    @TableField(exist = false)
    private Long deptId;
    /** 用户编码 */
    @ApiModelProperty(value = "用户编码")
    //@Excel(name = "用户编码", cellType = ColumnType.STRING, prompt = "用户编码")
    private Integer userCode;

    @ApiModelProperty(value = "用户编码展示字段")
    //@Excel(name = "用户编码", cellType = ColumnType.STRING, prompt = "用户编码")
    @TableField(exist = false)
    private String userCodeDesc;
    /**
     * 角色ID
     */
    @ApiModelProperty(value = "角色id")
    private Long roleId;
    /**
     * 角色名称
     */
    @ApiModelProperty(value = "角色名称")
    @TableField(exist = false)
    private String roleName;

    /**
     * 机构ID
     */
    @ApiModelProperty(value = "机构id")
    private Long organizationId;
    /**
     * 机构名称
     */
    @ApiModelProperty(value = "机构名称")
    @TableField(exist = false)
    private String organizationName;
    @TableField(exist = false)
    private Integer organizationNumber;
    @TableField(exist = false)
    @ApiModelProperty(value = "机构编号")
    private String organizationCode;

    public String getOrganizationCode() {
        return organizationCode;
    }

    public void setOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
    }

    /** 用户账号 */
    @ApiModelProperty(value = "用户名称")
    @Excel(name = "用户名称")
    private String userName;

    /** 用户昵称 */
    @ApiModelProperty(value = "姓名")
    @Excel(name = "姓名")
    private String nickName;

    /** 用户类型 */
    @ApiModelProperty(value = "用户类型")
    //@Excel(name = "用户类型")
    private String userType;

    /** 用户账号 */
    @ApiModelProperty(value = "部门名称")
    @Excel(name = "部门名称")
    @Pattern(regexp = "^((?!=|\\+|-|@|>|<|%).)((?!>|<|%).)", message = "部门不能含有特殊字符")
    private String dept;

    /** 用户邮箱 */
    @ApiModelProperty(value = "用户邮箱")
    @Excel(name = "用户邮箱")
    private String email;

    /** 手机号码 */
    @ApiModelProperty(value = "手机号码")
    @Excel(name = "手机号码")
    private String phonenumber;

    /** 用户性别 */
    @ApiModelProperty(value = "用户性别")
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    /** 密码 */
    @ApiModelProperty(value = "密码")
    private String password;

    /** 帐号状态（0正常 1停用） */
    @ApiModelProperty(value = "帐号状态（0正常 1停用）")
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    @ApiModelProperty(value = "删除标志（0代表存在 2代表删除）")
    private String delFlag;

    /** 登陆状态 */
    @ApiModelProperty(value = "登陆状态 0-首次登录；1-非首次登录")
    //@Excel(name = "登陆状态", type = Type.EXPORT)
    private String loginStatus;

    /** 最后登录IP */
    @ApiModelProperty(value = "最后登录IP")
    @Excel(name = "最后登录IP", type = Excel.Type.EXPORT)
    private String loginIp;


    /** 最后登录时间 */
    @ApiModelProperty(value = "最后登录时间")
    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Excel.Type.EXPORT)
    private Date loginDate;

    /** 密码最后修改时间 */
    @ApiModelProperty(value = "密码最后修改时间")
    private Date pwdUpdateDate;

    /** 锁定原因代码 */
    @ApiModelProperty(value = "锁定原因代码（如：PASSWORD_RETRY_EXCEEDED）")
    private String lockReason;

    /** 锁定时间 */
    @ApiModelProperty(value = "锁定时间")
    private Date lockTime;

    /** 密码连续错误次数 */
    @ApiModelProperty(value = "密码连续错误次数")
    private Integer pwdErrorCount;

    /** 最后一次密码错误时间 */
    @ApiModelProperty(value = "最后一次密码错误时间")
    private Date lastPwdErrorTime;

    /** 角色对象 */
    @TableField(exist = false)
    @ApiModelProperty(value = "角色对象")
    private List<SysRole> roles;
    @TableField(exist = false)
    /** 角色组 不需要验证空否则Excel导入用户时报错*/
    @ApiModelProperty(value = "角色组")
    private Long[] roleIds;
    @TableField(exist = false)
    /** 岗位组 */
    @ApiModelProperty(value = "岗位组")
    private Long[] postIds;
    /**
     * 登录角色
     */
    @TableField(exist = false)
    private Long loginRole;
    /**
     * 登录人机构
     */
    @TableField(exist = false)
    private Long loginOrganization;
    @TableField(exist = false)
    @ApiModelProperty(value = "起始创建时间")
    private Date beginTime;
    @TableField(exist = false)
    @ApiModelProperty(value = "终止创建时间")
    private Date endTime;


    public Long getLoginRole() {
        return loginRole;
    }

    public void setLoginRole(Long loginRole) {
        this.loginRole = loginRole;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public boolean isAdmin()
    {
        return isAdmin(this.userId);
    }

    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    @Xss(message = "用户昵称不能包含脚本字符")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    @Xss(message = "用户账号不能包含脚本字符")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过30个字符")
    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    public String getPhonenumber()
    {
        return phonenumber;
    }

    public void setPhonenumber(String phonenumber)
    {
        this.phonenumber = phonenumber;
    }

    public String getSex()
    {
        return sex;
    }

    public void setSex(String sex)
    {
        this.sex = sex;
    }


    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    public String getLoginIp()
    {
        return loginIp;
    }

    public void setLoginIp(String loginIp)
    {
        this.loginIp = loginIp;
    }

    public Date getLoginDate()
    {
        return loginDate;
    }

    public void setLoginDate(Date loginDate)
    {
        this.loginDate = loginDate;
    }

    public List<SysRole> getRoles()
    {
        return roles;
    }

    public void setRoles(List<SysRole> roles)
    {
        this.roles = roles;
    }

    public Long[] getRoleIds()
    {
        return roleIds;
    }

    public void setRoleIds(Long[] roleIds)
    {
        this.roleIds = roleIds;
    }

    public Long[] getPostIds()
    {
        return postIds;
    }

    public void setPostIds(Long[] postIds)
    {
        this.postIds = postIds;
    }

    public Long getRoleId()
    {
        return roleId;
    }

    public void setRoleId(Long roleId)
    {
        this.roleId = roleId;
    }

    public Integer getUserCode() {
        return userCode;
    }

    public void setUserCode(Integer userCode) {
        this.userCode = userCode;
    }

    public String getUserCodeDesc() {
        return userCodeDesc;
    }

    public void setUserCodeDesc(String userCodeDesc) {
        this.userCodeDesc = userCodeDesc;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(Long organizationId) {
        this.organizationId = organizationId;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }


    public String getLoginStatus() {
        return loginStatus;
    }

    public void setLoginStatus(String loginStatus) {
        this.loginStatus = loginStatus;
    }
    @Size(min = 0, max = 15, message = "所属部门不能超过15个字符")
    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public Long getLoginOrganization() {
        return loginOrganization;
    }

    public void setLoginOrganization(Long loginOrganization) {
        this.loginOrganization = loginOrganization;
    }

    public SysUser(Long userId) {
        this.userId = userId;
    }

    public Date getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public SysUser() {
    }

    public Integer getOrganizationNumber() {
        return organizationNumber;
    }

    public void setOrganizationNumber(Integer organizationNumber) {
        this.organizationNumber = organizationNumber;
    }

    public Date getPwdUpdateDate() {
        return pwdUpdateDate;
    }

    public String getLockReason() {
        return lockReason;
    }

    public void setLockReason(String lockReason) {
        this.lockReason = lockReason;
    }

    public Date getLockTime() {
        return lockTime;
    }

    public void setLockTime(Date lockTime) {
        this.lockTime = lockTime;
    }

    public Integer getPwdErrorCount() {
        return pwdErrorCount;
    }

    public void setPwdErrorCount(Integer pwdErrorCount) {
        this.pwdErrorCount = pwdErrorCount;
    }

    public Date getLastPwdErrorTime() {
        return lastPwdErrorTime;
    }

    public void setLastPwdErrorTime(Date lastPwdErrorTime) {
        this.lastPwdErrorTime = lastPwdErrorTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("userId", getUserId())
                .append("userCode",getUserCode())
                .append("dept", getDept())
                .append("organizationId",getOrganizationId())
                .append("userName", getUserName())
                .append("nickName", getNickName())
                .append("userType",getUserType())
                .append("email", getEmail())
                .append("phonenumber", getPhonenumber())
                .append("sex", getSex())
                .append("password", getPassword())
                .append("status", getStatus())
                .append("delFlag", getDelFlag())
                .append("loginStatus", getLoginStatus())
                .append("loginIp", getLoginIp())
                .append("loginDate", getLoginDate())
                .append("pwdUpdateDate", getPwdUpdateDate())
                .append("lockReason", getLockReason())
                .append("lockTime", getLockTime())
                .append("pwdErrorCount", getPwdErrorCount())
                .append("lastPwdErrorTime", getLastPwdErrorTime())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
