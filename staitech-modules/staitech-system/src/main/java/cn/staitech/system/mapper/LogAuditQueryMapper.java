package cn.staitech.system.mapper;

import cn.staitech.sft.logaudit.pojo.LogAuditObj;
import cn.staitech.system.domain.LogAuditPageQueryReq;
import cn.staitech.system.domain.vo.LogAuditPageQueryResp;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 日志稽查查询 Mapper 接口
 *
 * @author yxy
 * @since 2026-01-07
 */
@DS("slave")
public interface LogAuditQueryMapper extends BaseMapper<LogAuditObj> {

    List<LogAuditPageQueryResp> selectAll(LogAuditPageQueryReq req);

    long count(LogAuditPageQueryReq req);
}