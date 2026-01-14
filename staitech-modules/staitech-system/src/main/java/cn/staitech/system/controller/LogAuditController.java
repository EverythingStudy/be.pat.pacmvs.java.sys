package cn.staitech.system.controller;

import cn.staitech.common.core.domain.PageResponse;
import cn.staitech.common.core.domain.R;
import cn.staitech.common.security.utils.SecurityUtils;
import cn.staitech.sft.logaudit.annotation.LogAudit;
import cn.staitech.system.domain.LogAuditPageDownloadReq;
import cn.staitech.system.domain.LogAuditPageQueryReq;
import cn.staitech.system.domain.vo.LogAuditPageQueryResp;
import cn.staitech.system.domain.vo.MenuResp;
import cn.staitech.system.domain.vo.ProjectResp;
import cn.staitech.system.service.LogAuditQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * 日志管理Controller
 *
 * @author yxy
 * @since 2026-01-07
 */
@Slf4j
@RestController
@RequestMapping("/logAudit")
@Api(value = "日志管理", tags = "日志管理")
public class LogAuditController {
    @Resource
    private LogAuditQueryService logAuditQueryService;

    @ApiOperation(value = "所属项目列表")
    @PostMapping("/projectList")
    public R<List<ProjectResp>> projectList() {
        List<ProjectResp> resp = this.logAuditQueryService.projectList(SecurityUtils.getOrganizationId());
        return R.ok(resp);
    }

    @ApiOperation(value = "模块列表")
    @PostMapping("/moduleList")
    public R<List<MenuResp>> moduleList() {
        List<MenuResp> resp = this.logAuditQueryService.moduleList();
        return R.ok(resp);
    }

    @ApiOperation(value = "页面列表")
    @PostMapping("/pageList")
    public R<List<MenuResp>> pageList() {
        List<MenuResp> resp = this.logAuditQueryService.pageList();
        return R.ok(resp);
    }

    @ApiOperation(value = "分页查询列表")
    @PostMapping("/list")
    public R<PageResponse<LogAuditPageQueryResp>> list(@RequestBody @Validated LogAuditPageQueryReq req) {
        // 机构ID赋值
        req.setOrganizationId(SecurityUtils.getOrganizationId());
        PageResponse<LogAuditPageQueryResp> resp = this.logAuditQueryService.selectAll(req);
        return R.ok(resp);
    }

    @ApiOperation(value = "导出")
    @PostMapping("/export")
    @LogAudit(compareField = false)
    public void export(@RequestBody @Validated LogAuditPageDownloadReq req, HttpServletResponse response) throws IOException {
        String language = SecurityUtils.getLoginUser().getLanguage();
        // 机构ID赋值
        req.setOrganizationId(SecurityUtils.getOrganizationId());
        req.setPageNum(1);
        req.setPageSize(10000);
        LogAuditPageQueryReq queryReq = new LogAuditPageQueryReq();
        BeanUtils.copyProperties(req, queryReq);
        PageResponse<LogAuditPageQueryResp> list = this.logAuditQueryService.selectAll(queryReq);
        String fileName = this.logAuditQueryService.export(language, list, response);
        req.setOperationObjectValue("fileName", fileName);
    }
}
