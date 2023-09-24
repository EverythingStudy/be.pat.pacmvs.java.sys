package cn.staitech.system.api;

import cn.staitech.system.api.domain.LabelEntity;
import com.alibaba.fastjson2.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



/**
 * @Author wudi
 * @Date 2023/9/14 13:47
 * @desc 调用远程接口
 */
@FeignClient(name = "phyon",url = "http://172.31.2.210:8003/")
public interface RemoteLabelService {

    @PostMapping(value = "/get_label",consumes= MediaType.APPLICATION_JSON_VALUE)
    JSONObject getLabel(@RequestBody LabelEntity labelEntity);
}
