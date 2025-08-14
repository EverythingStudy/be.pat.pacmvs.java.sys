package cn.staitech.system.api.factory;

import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.RemoteBizService;
import cn.staitech.system.api.domain.biz.OrganTagQuery;
import cn.staitech.system.api.domain.biz.OrganTagQueryVo;
import cn.staitech.system.api.domain.biz.StructureTagPageQuery;
import cn.staitech.system.api.domain.biz.StructureTagPageVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 用户服务降级处理
 *
 * @author staitech
 */
@Component
public class RemoteBizFallbackFactory implements FallbackFactory<RemoteBizService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteBizFallbackFactory.class);


    @Override
    public RemoteBizService create(Throwable cause) {
        log.error("业务服务调用失败:{}", cause.getMessage());
        return new RemoteBizService() {
            @Override
            public R<List<StructureTagPageVo>> queryTag(StructureTagPageQuery req) throws Exception {
                return R.fail("获取标签失败:" + cause.getMessage());
            }

            /**
             * 查询脏器标签
             *
             * @param req 查询脏器标签
             * @return 查询脏器标签
             * @throws Exception
             */
            @Override
            public R<List<OrganTagQueryVo>> queryOrganTag(OrganTagQuery req) throws Exception {
                return R.fail("获取脏器标签失败:" + cause.getMessage());
            }
        };
    }
}
