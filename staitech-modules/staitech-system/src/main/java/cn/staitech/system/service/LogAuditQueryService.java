package cn.staitech.system.service;

import cn.staitech.common.core.domain.PageResponse;
import cn.staitech.sft.logaudit.pojo.LogAuditObj;
import cn.staitech.system.domain.LogAuditPageQueryReq;
import cn.staitech.system.domain.vo.LogAuditPageQueryResp;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 日志管理Service
 *
 * @author yxy
 * @since 2026-01-07
 */
public interface LogAuditQueryService extends IService<LogAuditObj> {
    /**
     * 分页查询列表
     *
     * @param req 日志管理分页查询列表请求类
     * @return 日志管理分页查询列表返回类
     * @author yxy
     * @since 2026-01-07
     */
    PageResponse<LogAuditPageQueryResp> selectAll(LogAuditPageQueryReq req);
}