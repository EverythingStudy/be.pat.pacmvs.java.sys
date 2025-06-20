package cn.staitech.system.api;

import cn.staitech.common.core.domain.R;
import cn.staitech.system.api.domain.biz.CheckUserOperation;
import cn.staitech.system.api.factory.RemoteAnnotationFallbackFactory;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 标注服务
 * 
 * @author staitech
 */
@FeignClient(contextId = "remoteAnnotationService", value = "staitech-annotation", fallbackFactory = RemoteAnnotationFallbackFactory.class)
public interface RemoteAnnotationService
{
    @PostMapping("/annotation/checkTagUsageStatus")
    R<Boolean> checkTagUsageStatus(@RequestParam("id") Long id) throws Exception;
    @PostMapping("/annotation/checkUserOperation")
    R<Boolean> checkUserOperation(@RequestBody CheckUserOperation req) throws Exception;
    @PostMapping("/annotation/countAnnoBySlide/{slideId}")
    R<Long> countAnnoBySlide(@PathVariable("slideId") Long slideId) throws Exception;
    @PostMapping("/annotation/countAnnoBySlides")
    R<Long> countAnnoBySlides(@RequestBody List<Long> slideIds) throws Exception;
    @PostMapping("/annotation/deleteBySlide")
    R<Boolean> deleteBySlide(@RequestBody List<Long> slideIds) throws Exception;
}
