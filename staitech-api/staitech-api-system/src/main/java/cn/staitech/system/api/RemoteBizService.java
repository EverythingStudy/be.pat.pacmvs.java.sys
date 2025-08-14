package cn.staitech.system.api;

import cn.staitech.common.core.constant.ServiceNameConstants;
import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.domain.biz.OrganTagQuery;
import cn.staitech.system.api.domain.biz.OrganTagQueryVo;
import cn.staitech.system.api.domain.biz.StructureTagPageQuery;
import cn.staitech.system.api.domain.biz.StructureTagPageVo;
import cn.staitech.system.api.factory.RemoteBizFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 业务服务
 *
 * @author staitech
 */
@FeignClient(contextId = "remoteBizService", value = ServiceNameConstants.SYSTEM_FR, fallbackFactory = RemoteBizFallbackFactory.class)
public interface RemoteBizService {
    @PostMapping("/structureTag/queryTag")
    R<List<StructureTagPageVo>> queryTag(@RequestBody StructureTagPageQuery req) throws Exception;

    /**
     * 查询脏器标签
     *
     * @param req 查询脏器标签
     * @return 查询脏器标签
     * @throws Exception
     */
    @PostMapping("/organTag/queryOrganTag")
    R<List<OrganTagQueryVo>> queryOrganTag(@RequestBody OrganTagQuery req) throws Exception;
}
