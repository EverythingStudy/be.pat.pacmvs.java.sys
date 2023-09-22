package cn.staitech.gateway.loadbalancer;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import cn.staitech.gateway.config.properties.SlideServerProperties;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.http.server.reactive.ServerHttpRequest;

import java.util.List;

/**
 * @Author: WANG Feng
 * @Date: 2023/06/28 15:38
 * @Description: 负载均衡策略的实现
 */
@AllArgsConstructor
public class ImageLoadBalancer {
    @Autowired
    private SlideServerProperties slideServerProperties;

    @Value("${intelligentAnno:1}")
    private String intelligentAnno;
    @Value("${intelligentEvaluation:1}")
    private String intelligentEvaluation;
    private static final Logger log = LoggerFactory.getLogger(ImageLoadBalancer.class);
    private DiscoveryClient discoveryClient;

    public ImageLoadBalancer(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    /**
     * 根据serviceId 筛选可用服务
     *
     * @param serviceId 服务ID
     * @param request   当前请求
     * @return
     */
    public ServiceInstance choose(String serviceId, ServerHttpRequest request) {
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);

        //注册中心无实例 抛出异常
        if (CollUtil.isEmpty(instances)) {
            log.warn("+++No instance available for {}", serviceId);
            throw new NotFoundException("No instance available for " + serviceId);
        }

        //注册中心只有1个实例，直接返回
        if (instances.size() == 1) {
            return instances.get(0);
        }

//        for (ServiceInstance instance : instances) {
//            log.info("serviceId:{} ,instance size：{} ,instace:{}", serviceId, instances.size(), JSON.toJSONString(instance));
//        }
//        log.info("---------request:serviceId:{}  ,uri:{}  ,rawpath:{}  ,host{}  ,port:{}", serviceId, request.getURI(), request.getURI().getRawPath(), request.getURI().getHost(), request.getURI().getPort());

        String rawPath = request.getURI().getRawPath();

        /**
         * 20230915 需求为智能标注与智能评审负载分离，支持场景为两节点
         */
        if (serviceId.equals("staitech-anno")) {
            if (rawPath.indexOf("intelligentEvaluation")>0) {
                for (ServiceInstance instance : instances) {
                    log.info("--------------uri:{}  ,host:{}  ,port:{}", instance.getUri(), instance.getHost(), instance.getPort());
                    if (intelligentEvaluation.equals(instance.getHost())) {
                        return instance;
                    }
                }
            }
            if (rawPath.indexOf("intelligentAnno")>0) {
                for (ServiceInstance instance : instances) {
                    log.info("--------------uri:{}  ,host:{}  ,port:{}", instance.getUri(), instance.getHost(), instance.getPort());
                    if (intelligentAnno.equals(instance.getHost())) {
                        return instance;
                    }
                }
            }
        }

        // 切片展示服务负载均衡 python-staitech-openslide
        if (serviceId.equals("python-staitech-openslide")) {
            Integer imageId = 0;
            // /showTileGam/<int:image_table>/<int:image_id>/<gam>/<tileGroup>/<int:tier>-<int:col>-<int:row>.<format>
            // /showTile/<int:image_table>/<int:image_id>/<tileGroup>/<int:tier>-<int:col>-<int:row>.<format>
            if (rawPath.startsWith("/showTileGam/") || rawPath.startsWith("/showTile/")) {
                String[] splitURL = rawPath.split("/");
                imageId = Integer.parseInt(splitURL[3].trim());
//                log.info("rawPath:{} ,imageId:{}", rawPath, imageId);
            }

            if (imageId > 0) {
                // 切片Slide主机列表
/*                for (Map.Entry<Integer, String> entry : slideServerProperties.getHosts().entrySet()) {
                    Integer mapKey = entry.getKey();
                    String mapValue = entry.getValue();
                    log.info("hostid:{} ,hostip:{}", mapKey, mapValue);
                }*/

                // 遍历可用实例元数据，若匹配则返回此实例
                for (ServiceInstance instance : instances) {
                    Integer mapKey = imageId % slideServerProperties.getHosts().size();
//                    log.info("--------------uri:{}  ,host:{}  ,port:{} ,config-host:{}", instance.getUri(), instance.getHost(), instance.getPort(), slideServerProperties.getHosts().get(mapKey).toString());
                    if (slideServerProperties.getHosts().get(mapKey).toString().equals(instance.getHost())) {
                        return instance;
                    }
                }
            }
        }

        // 文件上传服务负载均衡 staitech-openslide
        if (serviceId.equals("staitech-openslide")) {

            // 文件前置信息接口只定向到0号服务器
            if (rawPath.startsWith("/bigPicture/fileInformation")) {
                for (ServiceInstance instance : instances) {
                    //log.info("config-host:{}  ,instance -host:{}", slideServerProperties.getHosts().get(0).toString(), instance.getPort());
                    if (slideServerProperties.getHosts().get(0).toString().equals(instance.getHost())) {
                        return instance;
                    }
                }
            }

            Integer imageId = 0;

            // /file/bigPicture/uploadSlice?gimageId={1234}
            // /file/smallPicture/upload?gimageId={1234}
            if (rawPath.startsWith("/bigPicture/uploadSlice") || rawPath.startsWith("/smallPicture/upload")) {
                String query = request.getURI().getQuery().trim();
                query = query.replace("gimageId=", "").trim();
                imageId = Integer.parseInt(query);
                //log.info(" ----------------->>>>>> query:{}  ,imageId:{}", query, imageId);
            }

            // /file/statics/thumbnail/20230619/1411/0.jpg
            // /file/statics/macro/20221116/8/0.jpg
            // /file/statics/label/20221116/8/0.jpg
            if (rawPath.startsWith("/statics/thumbnail") || rawPath.startsWith("/statics/macro") || rawPath.startsWith("/statics/label")) {
                String[] splitURL = rawPath.split("/");
                imageId = Integer.parseInt(splitURL[4].trim());
            }

            if (imageId > 0) {
//                log.info("rawPath:{} ,imageId:{}", rawPath, imageId);
                // 切片Slide主机列表
/*                for (Map.Entry<Integer, String> entry : slideServerProperties.getHosts().entrySet()) {
                    Integer mapKey = entry.getKey();
                    String mapValue = entry.getValue();
                    log.info("hostid:{} ,hostip:{}", mapKey, mapValue);
                }*/

                // 遍历可用实例元数据，若匹配则返回此实例
                for (ServiceInstance instance : instances) {
                    Integer mapKey = imageId % slideServerProperties.getHosts().size();
//                    log.info("--------------uri:{}  ,host:{}  ,port:{} ,config-host:{}", instance.getUri(), instance.getHost(), instance.getPort(), slideServerProperties.getHosts().get(mapKey).toString());
                    if (slideServerProperties.getHosts().get(mapKey).toString().equals(instance.getHost())) {
                        return instance;
                    }
                }
            }
        }


        // 获取请求version，无则随机返回可用实例
//        String reqVersion = request.getHeaders().getFirst(CommonConstants.VERSION);
//        if (StrUtil.isBlank(reqVersion)) {
//            return instances.get(RandomUtil.randomInt(instances.size()));
//        }
        return instances.get(RandomUtil.randomInt(instances.size()));
    }

}