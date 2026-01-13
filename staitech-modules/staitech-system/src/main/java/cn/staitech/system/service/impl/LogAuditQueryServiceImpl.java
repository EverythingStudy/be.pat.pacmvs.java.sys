package cn.staitech.system.service.impl;

import cn.staitech.common.core.domain.PageResponse;
import cn.staitech.sft.logaudit.pojo.LogAuditObj;
import cn.staitech.system.api.domain.Project;
import cn.staitech.system.api.domain.SysUser;
import cn.staitech.system.domain.LogAuditPageQueryReq;
import cn.staitech.system.domain.SysMenu;
import cn.staitech.system.domain.vo.LogAuditPageQueryResp;
import cn.staitech.system.domain.vo.MenuResp;
import cn.staitech.system.domain.vo.ProjectResp;
import cn.staitech.system.enums.LogTypeEnum;
import cn.staitech.system.enums.OperationTypeEnum;
import cn.staitech.system.mapper.LogAuditQueryMapper;
import cn.staitech.system.mapper.ProjectQueryMapper;
import cn.staitech.system.mapper.SysMenuMapper;
import cn.staitech.system.mapper.SysUserMapper;
import cn.staitech.system.service.LogAuditQueryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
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
        return resps;
    }

    @Override
    public List<MenuResp> pageList() {
        List<MenuResp> resps = new ArrayList<>();
        List<String> order = Arrays.asList("用户管理", "角色管理", "机构管理", "原始切片", "项目阅片", "基础信息", "配置切片", "用户配置");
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
        return resps;
    }

    @Override
    public PageResponse<LogAuditPageQueryResp> selectAll(LogAuditPageQueryReq req) {
        PageHelper.startPage(req.getPageNum(), req.getPageSize());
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
                    SysMenu menu = this.menuMapper.selectById(resp.getModuleId());
                    if (menu != null) {
                        resp.setModuleName(menu.getMenuName());
                        resp.setModuleNameEn(menu.getMenuNameEn());
                    }
                }
                if (resp.getPageId() != null) {
                    SysMenu menu = this.menuMapper.selectById(resp.getPageId());
                    if (menu != null) {
                        resp.setPageName(menu.getMenuName());
                        resp.setPageNameEn(menu.getMenuNameEn());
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
        return PageResponse.buildPageResponse(result);
    }
}
