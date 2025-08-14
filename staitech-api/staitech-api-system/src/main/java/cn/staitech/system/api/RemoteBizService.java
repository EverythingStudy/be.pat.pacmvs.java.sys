package cn.staitech.system.api;

import cn.staitech.common.core.constant.ServiceNameConstants;
import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.domain.biz.*;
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
     * @throws Exception Exception
     */
    @PostMapping("/organTag/queryOrganTag")
    R<List<OrganTagQueryVo>> queryOrganTag(@RequestBody OrganTagQuery req) throws Exception;

    /**
     * 添加脏器
     *
     * @param req 添加脏器
     * @return 脏器ID
     * @throws Exception Exception
     */
    @PostMapping("/slide/addSingleSlide")
    R<Long> addSingleSlide(@RequestBody AddSingleSlide req) throws Exception;

    /**
     * 删除脏器
     *
     * @param req 删除脏器
     * @return 脏器ID
     * @throws Exception Exception
     */
    @PostMapping("/slide/delSingleSlide")
    R<String> delSingleSlide(@RequestBody DelSingleSlide req) throws Exception;
}
