package com.reigistercenter;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.recipes.cache.CuratorCache;
import org.apache.curator.utils.ZKPaths;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;



/**
 * 服务发现实现类：从Zookeeper获取服务实例列表并监听变化
 */
@Component
public class ServiceDiscovery {
    private static final String BASE_PATH = "/services";
    private static final Map<String, List<String>> serviceCache = new ConcurrentHashMap<>();
    private static final Logger log = LoggerFactory.getLogger(ServiceDiscovery.class);
    //定义cacheMap：存储服务名与CuratorCache的映射，用于管理缓存生命周期
    private final Map<String, CuratorCache> cacheMap = new ConcurrentHashMap<>();
    @Autowired
    private CuratorFramework curatorFramework;

    //发现指定服务的所有实例
    public List<String> discover(String serviceName) throws Exception{
        String servicePath = ZKPaths.makePath(BASE_PATH,serviceName);

        if(!serviceCache.containsKey(serviceName)){
           refreshServiceInstances(serviceName,servicePath);
        }
        return serviceCache.get(serviceName);
    }

    /**
     * 刷新服务实例列表
     */
    private void refreshServiceInstances(String serviceName, String servicePath) throws Exception{
        List<String> instances = new ArrayList<>(); // 创建空列表而不是使用null
        // 检查服务路径是否存在
        if (curatorFramework.checkExists().forPath(servicePath) != null) {
            // 获取子节点列表，避免空指针
            List<String> children = curatorFramework.getChildren().forPath(servicePath);
            if (children != null) {
                instances.addAll(children);
            }
        }
        // 始终放入非null的列表
        serviceCache.put(serviceName, instances);
    }
    /**
     * 注册节点变化监听器：实时感知服务上下线
     */
    private void registerListener(String serviceName, String servicePath) throws Exception {
        CuratorCache cache = CuratorCache.build(curatorFramework, servicePath);
        cache.listenable().addListener((type, oldData, data) -> {
            // 处理节点变化事件
            log.info("服务实例变化: 类型=" + type + ", 路径=" + (data != null ? data.getPath() : "null"));
            try {
                refreshServiceInstances(serviceName, servicePath);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        cache.start();
        // 存储缓存实例，便于后续关闭（可选，根据需要管理生命周期）
        cacheMap.put(serviceName, cache);
    }


}
