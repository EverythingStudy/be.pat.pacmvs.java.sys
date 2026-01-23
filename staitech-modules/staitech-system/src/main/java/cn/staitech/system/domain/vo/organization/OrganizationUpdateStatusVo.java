package cn.staitech.system.domain.vo.organization;

import cn.staitech.common.core.constant.ScheduleConstants;
import cn.staitech.common.core.enums.RoleLevel;
import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.enums.OrganizationStatusEnum;
import cn.staitech.system.utils.LogFieldConvertConstants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author gjt.
 * @data 2023/5/30 17:12
 */
@Data
public class OrganizationUpdateStatusVo extends LogAuditBaseReq<OrganizationSelectResVo> {
    @NotNull(message = "{OrganizationUpdateStatusVo.organizationId.notNull}")
    @ApiModelProperty(value = "机构id", required = true)
    @IgnoreLogField
    private Long organizationId;

    @ApiModelProperty(value = "状态", required = true)
    @LogFieldEnumConvert(enumClass = OrganizationStatusEnum.class, valueField = LogFieldConvertConstants.VALUE, convertField = LogFieldConvertConstants.LABEL)
    private Long status;

}
