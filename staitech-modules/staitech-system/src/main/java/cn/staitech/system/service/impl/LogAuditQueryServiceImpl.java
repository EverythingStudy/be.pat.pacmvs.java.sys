package cn.staitech.system.service.impl;

import cn.staitech.common.core.domain.PageResponse;
import cn.staitech.sft.logaudit.pojo.LogAuditObj;
import cn.staitech.system.api.domain.Project;
import cn.staitech.system.api.domain.SysUser;
import cn.staitech.system.domain.LogAuditPageQueryReq;
import cn.staitech.system.domain.SysMenu;
import cn.staitech.system.domain.vo.LogAuditPageQueryResp;
import cn.staitech.system.enums.LogTypeEnum;
import cn.staitech.system.enums.OperationTypeEnum;
import cn.staitech.system.mapper.LogAuditQueryMapper;
import cn.staitech.system.mapper.ProjectQueryMapper;
import cn.staitech.system.mapper.SysMenuMapper;
import cn.staitech.system.mapper.SysUserMapper;
import cn.staitech.system.service.LogAuditQueryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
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
                    SysUser user = this.userMapper.selectById(resp.getCreateBy());
                    if (user != null) {
                        resp.setCreateByName(user.getUserName());
                    }
                }
            }
        }
        return PageResponse.buildPageResponse(result);
    }
}
