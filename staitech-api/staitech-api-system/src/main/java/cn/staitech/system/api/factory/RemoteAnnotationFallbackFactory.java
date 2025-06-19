package cn.staitech.system.api.factory;

import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.RemoteAnnotationService;
import cn.staitech.system.api.domain.biz.CheckUserOperation;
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
public class RemoteAnnotationFallbackFactory implements FallbackFactory<RemoteAnnotationService>
{
    private static final Logger log = LoggerFactory.getLogger(RemoteAnnotationFallbackFactory.class);


    @Override
    public RemoteAnnotationService create(Throwable cause) {
        log.error("标注服务调用失败:{}", cause.getMessage());
        return new RemoteAnnotationService() {
            @Override
            public R<Boolean> checkTagUsageStatus(Long id) throws Exception {
                return R.fail("获取标签使用状态失败:" + cause.getMessage());
            }

            @Override
            public R<Boolean> checkUserOperation(CheckUserOperation req) throws Exception {
                return R.fail("检查是否存在用户的标注数据失败:" + cause.getMessage());
            }

            @Override
            public R<Long> countAnnoBySlide(Long slideId) throws Exception {
                return R.fail("获取标注数量失败:" + cause.getMessage()) ;
            }

            @Override
            public R<Long> countAnnoBySlides(List<Long> slideIds) throws Exception {
                return R.fail("获取标注数量失败:" + cause.getMessage());
            }

            @Override
            public R<Boolean> deleteBySlide(List<Long> slideIds) throws Exception {
                return R.fail("删除标注失败:" + cause.getMessage());
            }
        };
    }
}
