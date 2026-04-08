package cn.staitech.system.service.impl;

import cn.staitech.common.core.domain.PageResponse;
import cn.staitech.sft.logaudit.pojo.ChangeData;
import cn.staitech.sft.logaudit.pojo.ChangeField;
import cn.staitech.sft.logaudit.pojo.LogAuditObj;
import cn.staitech.sft.logaudit.req.OperationObjectReq;
import cn.staitech.system.api.domain.Project;
import cn.staitech.system.api.domain.SysUser;
import cn.staitech.system.domain.LogAuditPageQueryReq;
import cn.staitech.system.domain.SysMenu;
import cn.staitech.system.domain.vo.*;
import cn.staitech.system.enums.LogTypeEnum;
import cn.staitech.system.enums.OperationTypeEnum;
import cn.staitech.system.mapper.LogAuditQueryMapper;
import cn.staitech.system.mapper.ProjectQueryMapper;
import cn.staitech.system.mapper.SysMenuMapper;
import cn.staitech.system.mapper.SysUserMapper;
import cn.staitech.system.service.LogAuditQueryService;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * 日志管理Service实现类
 *
 * @author yxy
 * @since 2026-01-07
 */
@Service
public class LogAuditQueryServiceImpl extends ServiceImpl<LogAuditQueryMapper, LogAuditObj> implements LogAuditQueryService {
    @Resource
    private ProjectQueryMapper projectQueryMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysUserMapper userMapper;

    @Override
    public List<ProjectResp> projectList(Long organizationId) {
        List<ProjectResp> resps = new ArrayList<>();
        LambdaQueryWrapper<Project> qw = new LambdaQueryWrapper<>();
        qw.eq(Project::getOrganizationId, organizationId);
        qw.eq(Project::getDelFlag, "0");
        qw.orderByDesc(Project::getProjectId);
        List<Project> list = this.projectQueryMapper.selectList(qw);
        if (!CollectionUtils.isEmpty(list)) {
            for (Project project : list) {
                ProjectResp projectResp = new ProjectResp();
                projectResp.setProjectId(project.getProjectId());
                projectResp.setProjectName(project.getTopicName());
                resps.add(projectResp);
            }
        }
        return resps;
    }

    @Override
    public List<MenuResp> moduleList() {
        List<MenuResp> resps = new ArrayList<>();
        List<String> order = Arrays.asList("系统管理", "切片管理", "数字阅片");
        LambdaQueryWrapper<SysMenu> qw = new LambdaQueryWrapper<>();
        qw.in(SysMenu::getMenuName, order);
        qw.select(SysMenu::getMenuId, SysMenu::getMenuName, SysMenu::getMenuNameEn);
        List<SysMenu> list = this.menuMapper.selectList(qw);
        if (!CollectionUtils.isEmpty(list)) {
            list.sort(Comparator.comparingInt(item -> order.indexOf(item.getMenuName())));
            for (SysMenu menu : list) {
                MenuResp resp = new MenuResp();
                resp.setMenuId(menu.getMenuId());
                resp.setMenuName(menu.getMenuName());
                resp.setMenuNameEn(menu.getMenuNameEn());
                resps.add(resp);
            }
        }
        MenuResp resp = new MenuResp();
        resp.setMenuId(-1L);
        resp.setMenuName("个人中心");
        resp.setMenuNameEn("User Center");
        resps.add(resp);

        MenuResp resp3 = new MenuResp();
        resp3.setMenuId(-3L);
        resp3.setMenuName("首页");
        resp3.setMenuNameEn("Home Page");
        resps.add(resp3);
        return resps;
    }

    @Override
    public List<MenuResp> pageList() {
        List<MenuResp> resps = new ArrayList<>();
        List<String> order = Arrays.asList("用户管理", "角色管理", "机构管理", "原始切片", "项目阅片", "基础信息", "配置切片", "用户配置", "日志管理");
        LambdaQueryWrapper<SysMenu> qw = new LambdaQueryWrapper<>();
        qw.in(SysMenu::getMenuName, order);
        qw.select(SysMenu::getMenuId, SysMenu::getMenuName, SysMenu::getMenuNameEn);
        List<SysMenu> list = this.menuMapper.selectList(qw);
        if (!CollectionUtils.isEmpty(list)) {
            list.sort(Comparator.comparingInt(item -> order.indexOf(item.getMenuName())));
            for (SysMenu menu : list) {
                MenuResp resp = new MenuResp();
                resp.setMenuId(menu.getMenuId());
                resp.setMenuName(menu.getMenuName());
                resp.setMenuNameEn(menu.getMenuNameEn());
                resps.add(resp);
            }
        }
        MenuResp resp = new MenuResp();
        resp.setMenuId(0L);
        resp.setMenuName("Viewer");
        resp.setMenuNameEn("Viewer");
        resps.add(resp);

        MenuResp resp1 = new MenuResp();
        resp1.setMenuId(-2L);
        resp1.setMenuName("密码管理");
        resp1.setMenuNameEn("Password Management");
        resps.add(resp1);

        MenuResp resp3 = new MenuResp();
        resp3.setMenuId(-3L);
        resp3.setMenuName("首页");
        resp3.setMenuNameEn("Home Page");
        resps.add(resp3);
        return resps;
    }

    @Override
    public PageResponse<LogAuditPageQueryResp> selectAll(LogAuditPageQueryReq req) {
        // 查询总数量
        long total = this.baseMapper.count(req);
        // 分页查询
        Integer offset = (req.getPageNum() - 1) * req.getPageSize();
        req.setOffset(offset);
        List<LogAuditPageQueryResp> result = this.baseMapper.selectAll(req);
        if (!CollectionUtils.isEmpty(result)) {
            for (LogAuditPageQueryResp resp : result) {
                if (resp.getLogType() != null) {
                    LogTypeEnum logTypeEnum = LogTypeEnum.getLogTypeEnum(resp.getLogType());
                    if (logTypeEnum != null) {
                        resp.setLogTypeName(logTypeEnum.getInfo());
                        resp.setLogTypeNameEn(logTypeEnum.getInfoEn());
                    }
                }
                if (resp.getProjectId() != null) {
                    Project project = this.projectQueryMapper.selectById(resp.getProjectId());
                    if (project != null) {
                        resp.setProjectName(project.getTopicName());
                    }
                }
                if (resp.getModuleId() != null) {
                    if (resp.getModuleId() == -1) {
                        resp.setModuleName("个人中心");
                        resp.setModuleNameEn("User Center");
                    } else if (resp.getModuleId() == -3) {
                        resp.setModuleName("首页");
                        resp.setModuleNameEn("Home Page");
                    } else {
                        SysMenu menu = this.menuMapper.selectById(resp.getModuleId());
                        if (menu != null) {
                            resp.setModuleName(menu.getMenuName());
                            resp.setModuleNameEn(menu.getMenuNameEn());
                        }
                    }
                }
                if (resp.getPageId() != null) {
                    if (resp.getPageId() == 0) {
                        resp.setPageName("Viewer");
                        resp.setPageNameEn("Viewer");
                    } else if (resp.getPageId() == -2) {
                        resp.setPageName("密码管理");
                        resp.setPageNameEn("Password Management");
                    } else if (resp.getPageId() == -3) {
                        resp.setPageName("首页");
                        resp.setPageNameEn("Home Page");
                    } else {
                        SysMenu menu = this.menuMapper.selectById(resp.getPageId());
                        if (menu != null) {
                            resp.setPageName(menu.getMenuName());
                            resp.setPageNameEn(menu.getMenuNameEn());
                        }
                    }
                }
                if (resp.getOperationTypeId() != null) {
                    OperationTypeEnum typeEnum = OperationTypeEnum.getLogTypeEnum(resp.getOperationTypeId());
                    if (typeEnum != null) {
                        resp.setOperationTypeName(typeEnum.getInfo());
                        resp.setOperationTypeNameEn(typeEnum.getInfoEn());
                    }
                }
                if (resp.getCreateBy() != null) {
                    if (resp.getCreateBy() == 0) {
                        resp.setCreateByName("系统自动");
                        resp.setCreateByNameEn("System Auto");
                    } else {
                        SysUser user = this.userMapper.selectById(resp.getCreateBy());
                        if (user != null) {
                            resp.setCreateByName(user.getUserName());
                        }
                    }
                }
            }
        }
        PageResponse<LogAuditPageQueryResp> resp = new PageResponse<>();
        resp.setPageNum(req.getPageNum());
        resp.setPageSize(req.getPageSize());
        resp.setTotal(total);
        resp.setList(result);
        long totalPages = (total + req.getPageSize() - 1) / req.getPageSize();
        resp.setPages(totalPages);
        return resp;
    }

    @Override
    public String export(String language, PageResponse<LogAuditPageQueryResp> list, HttpServletResponse response) {
        String fileName = "Log_" + System.currentTimeMillis() + ".xlsx";
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            // 设置文件名（防止中文乱码）
            String encodeFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString());
            // 兼容不同浏览器
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + encodeFileName);
            List<Object> data = new ArrayList<>();
            if (!CollectionUtils.isEmpty(list.getList())) {
                for (LogAuditPageQueryResp resp : list.getList()) {
                    if ("en-us".equals(language)) {
                        List<LogAuditExcelEnVO> enExcel = this.buildEnExcel(resp);
                        data.addAll(enExcel);
                    } else {
                        List<LogAuditExcelVO> excel = this.buildExcel(resp);
                        data.addAll(excel);
                    }
                }
                if ("en-us".equals(language)) {
                    EasyExcel.write(response.getOutputStream(), LogAuditExcelEnVO.class).sheet().doWrite(data);
                } else {
                    EasyExcel.write(response.getOutputStream(), LogAuditExcelVO.class).sheet().doWrite(data);
                }
            }
        } catch (Exception e) {
            log.error("日志导出异常:", e);
        }
        return fileName;
    }

    private List<LogAuditExcelVO> buildExcel(LogAuditPageQueryResp resp) {
        List<LogAuditExcelVO> vos = new ArrayList<>();
        // 主行
        LogAuditExcelVO parent = new LogAuditExcelVO();
        parent.setIndex(resp.getLogAuditId().toString());
        parent.setLogTypeName(resp.getLogTypeName());
        parent.setProjectName(resp.getProjectName());
        parent.setModuleName(resp.getModuleName());
        parent.setPageName(resp.getPageName());
        parent.setOperationTypeName(resp.getOperationTypeName());
        parent.setOperationObject(this.buildOperationObject(resp.getOperationObjects(), false));
        parent.setReason(resp.getReason());
        parent.setCreateByName(resp.getCreateByName());
        parent.setIp(resp.getIp());
        parent.setCreateTime(resp.getCreateTime());
        vos.add(parent);
        // 字段行
        if (resp.getChangeData() != null && !CollectionUtils.isEmpty(resp.getChangeData().getChangeFields())) {
            for (int i = 0; i < resp.getChangeData().getChangeFields().size(); i++) {
                ChangeField changeField = resp.getChangeData().getChangeFields().get(i);
                LogAuditExcelVO field = new LogAuditExcelVO();
                BeanUtils.copyProperties(parent, field);
                field.setIndex(parent.getIndex() + "-" + (i + 1));
                field.setFieldName(changeField.getFieldName());
                // 字段类型：1-基础类型才能比较
                if (changeField.getFieldType() == 1) {
                    if (changeField.getBefore() != null) {
                        if (changeField.getBefore() instanceof BigDecimal) {
                            String before = ((BigDecimal) changeField.getBefore()).stripTrailingZeros().toPlainString();
                            field.setBefore(before);
                        } else {
                            field.setBefore(changeField.getBefore().toString());
                        }
                    }
                    if (changeField.getAfter() != null) {
                        if (changeField.getAfter() instanceof BigDecimal) {
                            String after = ((BigDecimal) changeField.getAfter()).stripTrailingZeros().toPlainString();
                            field.setAfter(after);
                        } else {
                            field.setAfter(changeField.getAfter().toString());
                        }
                    }
                }
                vos.add(field);
                // 子行
                if (!CollectionUtils.isEmpty(changeField.getChildren())) {
                    for (int j = 0; j < changeField.getChildren().size(); j++) {
                        ChangeData changeData = changeField.getChildren().get(j);
                        LogAuditExcelVO child = new LogAuditExcelVO();
                        BeanUtils.copyProperties(parent, child);
                        child.setIndex(field.getIndex() + "-" + (j + 1));
                        child.setOperationObject(this.buildOperationObject(changeData.getOperationObjects(), false));
                        vos.add(child);
                        // 子字段行
                        for (int k = 0; k < changeData.getChangeFields().size(); k++) {
                            ChangeField childchangeField = changeData.getChangeFields().get(k);
                            LogAuditExcelVO childField = new LogAuditExcelVO();
                            BeanUtils.copyProperties(child, childField);
                            childField.setIndex(child.getIndex() + "-" + (k + 1));
                            childField.setFieldName(childchangeField.getFieldName());
                            if (childchangeField.getBefore() != null) {
                                if (childchangeField.getBefore() instanceof BigDecimal) {
                                    String before = ((BigDecimal) childchangeField.getBefore()).stripTrailingZeros().toPlainString();
                                    childField.setBefore(before);
                                } else {
                                    childField.setBefore(childchangeField.getBefore().toString());
                                }
                            }
                            if (childchangeField.getAfter() != null) {
                                if (childchangeField.getAfter() instanceof BigDecimal) {
                                    String after = ((BigDecimal) childchangeField.getAfter()).stripTrailingZeros().toPlainString();
                                    childField.setAfter(after);
                                } else {
                                    childField.setAfter(childchangeField.getAfter().toString());
                                }
                            }
                            vos.add(childField);
                        }
                    }
                }
            }
        }
        return vos;
    }

    private String buildOperationObject(List<OperationObjectReq> operationObjects, boolean isEn) {
        StringBuilder stringBuilder = new StringBuilder();
        if (!CollectionUtils.isEmpty(operationObjects)) {
            for (OperationObjectReq o : operationObjects) {
                if (isEn) {
                    stringBuilder.append(o.getNameEn()).append(":").append(StringUtils.isEmpty(o.getValueEn()) ? o.getValue() : o.getValueEn()).append(",");
                } else {
                    stringBuilder.append(o.getName()).append("：").append(o.getValue()).append("，");
                }
            }
            stringBuilder.setLength(stringBuilder.length() - 1);
        }
        return stringBuilder.toString();
    }

    private List<LogAuditExcelEnVO> buildEnExcel(LogAuditPageQueryResp resp) {
        List<LogAuditExcelEnVO> vos = new ArrayList<>();
        // 主行
        LogAuditExcelEnVO parent = new LogAuditExcelEnVO();
        parent.setIndex(resp.getLogAuditId().toString());
        parent.setLogTypeName(resp.getLogTypeNameEn());
        parent.setProjectName(resp.getProjectName());
        parent.setModuleName(resp.getModuleNameEn());
        parent.setPageName(resp.getPageNameEn());
        parent.setOperationTypeName(resp.getOperationTypeNameEn());
        parent.setOperationObject(this.buildOperationObject(resp.getOperationObjects(), true));
        parent.setReason(resp.getReason());
        parent.setCreateByName(resp.getCreateByNameEn() != null ? resp.getCreateByNameEn() : resp.getCreateByName());
        parent.setIp(resp.getIp());
        parent.setCreateTime(resp.getCreateTime());
        vos.add(parent);
        // 字段行
        if (resp.getChangeData() != null && !CollectionUtils.isEmpty(resp.getChangeData().getChangeFields())) {
            for (int i = 0; i < resp.getChangeData().getChangeFields().size(); i++) {
                ChangeField changeField = resp.getChangeData().getChangeFields().get(i);
                LogAuditExcelEnVO field = new LogAuditExcelEnVO();
                BeanUtils.copyProperties(parent, field);
                field.setIndex(parent.getIndex() + "-" + (i + 1));
                field.setFieldName(changeField.getFieldNameEn());
                // 字段类型：1-基础类型才能比较
                if (changeField.getFieldType() == 1) {
                    if (changeField.getBeforeEn() != null) {
                        if (changeField.getBeforeEn() instanceof BigDecimal) {
                            String before = ((BigDecimal) changeField.getBeforeEn()).stripTrailingZeros().toPlainString();
                            field.setBefore(before);
                        } else {
                            field.setBefore(changeField.getBeforeEn().toString());
                        }
                    } else if (changeField.getBefore() != null) {
                        if (changeField.getBefore() instanceof BigDecimal) {
                            String before = ((BigDecimal) changeField.getBefore()).stripTrailingZeros().toPlainString();
                            field.setBefore(before);
                        } else {
                            field.setBefore(changeField.getBefore().toString());
                        }
                    }
                    if (changeField.getAfterEn() != null) {
                        if (changeField.getAfterEn() instanceof BigDecimal) {
                            String after = ((BigDecimal) changeField.getAfterEn()).stripTrailingZeros().toPlainString();
                            field.setAfter(after);
                        } else {
                            field.setAfter(changeField.getAfterEn().toString());
                        }
                    } else if (changeField.getAfter() != null) {
                        if (changeField.getAfter() instanceof BigDecimal) {
                            String after = ((BigDecimal) changeField.getAfter()).stripTrailingZeros().toPlainString();
                            field.setAfter(after);
                        } else {
                            field.setAfter(changeField.getAfter().toString());
                        }
                    }
                }
                vos.add(field);
                // 子行
                if (!CollectionUtils.isEmpty(changeField.getChildren())) {
                    for (int j = 0; j < changeField.getChildren().size(); j++) {
                        ChangeData changeData = changeField.getChildren().get(j);
                        LogAuditExcelEnVO child = new LogAuditExcelEnVO();
                        BeanUtils.copyProperties(parent, child);
                        child.setIndex(field.getIndex() + "-" + (j + 1));
                        child.setOperationObject(this.buildOperationObject(changeData.getOperationObjects(), true));
                        vos.add(child);
                        // 子字段行
                        for (int k = 0; k < changeData.getChangeFields().size(); k++) {
                            ChangeField childchangeField = changeData.getChangeFields().get(k);
                            LogAuditExcelEnVO childField = new LogAuditExcelEnVO();
                            BeanUtils.copyProperties(child, childField);
                            childField.setIndex(child.getIndex() + "-" + (k + 1));
                            childField.setFieldName(childchangeField.getFieldNameEn());
                            if (childchangeField.getBeforeEn() != null) {
                                if (childchangeField.getBeforeEn() instanceof BigDecimal) {
                                    String before = ((BigDecimal) childchangeField.getBeforeEn()).stripTrailingZeros().toPlainString();
                                    childField.setBefore(before);
                                } else {
                                    childField.setBefore(childchangeField.getBeforeEn().toString());
                                }
                            } else if (childchangeField.getBefore() != null) {
                                if (childchangeField.getBefore() instanceof BigDecimal) {
                                    String before = ((BigDecimal) childchangeField.getBefore()).stripTrailingZeros().toPlainString();
                                    childField.setBefore(before);
                                } else {
                                    childField.setBefore(childchangeField.getBefore().toString());
                                }
                            }
                            if (childchangeField.getAfterEn() != null) {
                                if (childchangeField.getAfterEn() instanceof BigDecimal) {
                                    String after = ((BigDecimal) childchangeField.getAfterEn()).stripTrailingZeros().toPlainString();
                                    childField.setAfter(after);
                                } else {
                                    childField.setAfter(childchangeField.getAfterEn().toString());
                                }
                            } else if (childchangeField.getAfter() != null) {
                                if (childchangeField.getAfter() instanceof BigDecimal) {
                                    String after = ((BigDecimal) childchangeField.getAfter()).stripTrailingZeros().toPlainString();
                                    childField.setAfter(after);
                                } else {
                                    childField.setAfter(childchangeField.getAfter().toString());
                                }
                            }
                            vos.add(childField);
                        }
                    }
                }
            }
        }
        return vos;
    }
}
