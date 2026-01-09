package cn.staitech.system.controller;

import cn.staitech.common.core.domain.PageResponse;
import cn.staitech.common.core.domain.R;
import cn.staitech.common.security.utils.SecurityUtils;
import cn.staitech.system.domain.LogAuditPageQueryReq;
import cn.staitech.system.domain.vo.LogAuditPageQueryResp;
import cn.staitech.system.service.LogAuditQueryService;
import io.swagger.annotations.Api;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 日志管理Controller
 *
 * @author yxy
 * @since 2026-01-07
 */
@Slf4j
@RestController
@RequestMapping("/logAudit")
@Api(value = "日志管理", tags = "I18n")
public class LogAuditController {
    @Resource
    private LogAuditQueryService logAuditQueryService;

    @Operation(summary = "分页查询列表")
    @PostMapping("/list")
    public R<PageResponse<LogAuditPageQueryResp>> list(@RequestBody @Validated LogAuditPageQueryReq req) {
        // 机构ID赋值
        req.setOrganizationId(SecurityUtils.getOrganizationId());
        PageResponse<LogAuditPageQueryResp> resp = this.logAuditQueryService.selectAll(req);
        return R.ok(resp);
    }

    @Operation(summary = "导出")
    @PostMapping("/export")
    public void export(@RequestBody @Validated LogAuditPageQueryReq req, HttpServletResponse response) throws IOException {

    }
}
