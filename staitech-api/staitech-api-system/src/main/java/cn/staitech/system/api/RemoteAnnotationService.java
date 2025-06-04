package cn.staitech.system.api;

import cn.staitech.common.core.constant.ServiceNameConstants;
import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.factory.RemoteAnnotationFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * 标注服务
 * 
 * @author staitech
 */
@FeignClient(contextId = "remoteAnnotationService", value = ServiceNameConstants.SYSTEM_ANNO, fallbackFactory = RemoteAnnotationFallbackFactory.class)
public interface RemoteAnnotationService
{
    @PostMapping("/annotation/checkTagUsageStatus")
    R<Boolean> checkTagUsageStatus(@RequestParam("id") Long id) throws Exception;
}
