package com.configcenter;

import org.apache.curator.framework.recipes.cache.CuratorCache;
import org.apache.curator.framework.recipes.cache.CuratorCacheListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.curator.framework.CuratorFramework;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ZookeeperConfigClient {
    private static final Logger log = LoggerFactory.getLogger(ZookeeperConfigClient.class);

    //配置在Zookeeper中的根路径
    private static final String CONFIG_PATH = "/config";

    private final Map<String, Map<String,String>> configCache = new ConcurrentHashMap<>();

    @Autowired
    private CuratorFramework curatorFramework;

    // 当前应用名（从配置文件获取）
    @Value("${spring.application.name}")
    private String appName;

    // 应用专属配置路径：/configs/{appName}
    private String appConfigPath;

    @PostConstruct
    public void init() throws Exception{
        appConfigPath = CONFIG_PATH+"/"+appName;
        loadConfig();
        registerConfigListner();
        log.info("配置中心客户端初始化完成，应用配置路径：{}", appConfigPath);
    }

    // 加载配置
    private void loadConfig() throws Exception{
        if(curatorFramework.checkExists().forPath(appConfigPath)==null){
            curatorFramework.create().creatingParentsIfNeeded().forPath(appConfigPath);
            log.warn("配置路径不存在，已自动创建：{}", appConfigPath);
            return;
        }
        Map<String,String> configMap = new HashMap<>();
        for(String configKey: curatorFramework.getChildren().forPath(appConfigPath)){
            String configPath = appConfigPath+"/"+configKey;
            byte[] data = curatorFramework.getData().forPath(configPath);
            configMap.put(configKey,new String(data, StandardCharsets.UTF_8));
        }
    }

    private void registerConfigListner(){
        CuratorCache cache = CuratorCache.build(curatorFramework,appConfigPath);
        CuratorCacheListener listener = CuratorCacheListener.builder().
                forCreates(data -> handleConfigChange(data.getPath(),"新增")).
                forChanges((oldData, data) -> handleConfigChange(data.getPath(),"修改")).
                forDeletes(oldData -> handleConfigChange(oldData.getPath(),"删除")).build();

        cache.listenable().addListener(listener);
        cache.start();
        log.info("配置监听器启动成功，监听路径：{}", appConfigPath);
    }

    private void handleConfigChange(String configPath, String changeType){
        try {
            // 1. 校验路径合法性：必须以应用配置根路径为前缀，且不能是根路径本身
            if (!configPath.startsWith(appConfigPath) || configPath.equals(appConfigPath)) {
                log.warn("忽略非当前应用的配置变化，路径：{}，当前应用路径：{}", configPath, appConfigPath);
                return;
            }

            // 2. 计算子串起始索引，避免越界
            int startIndex = appConfigPath.length() + 1;
            if (startIndex >= configPath.length()) {
                log.error("配置路径格式错误，路径：{}，起始索引：{}", configPath, startIndex);
                return;
            }

            // 3. 解析配置键（如从/configs/search-service/db.url中提取db.url）
            String configKey = configPath.substring(startIndex);
            Map<String, String> configMap = configCache.getOrDefault(appName, new ConcurrentHashMap<>());

            if ("删除".equals(changeType)) {
                configMap.remove(configKey);
            } else {
                // 新增或更新：读取最新配置值
                byte[] data = curatorFramework.getData().forPath(configPath);
                configMap.put(configKey, new String(data, StandardCharsets.UTF_8));
            }

            configCache.put(appName, configMap);
            log.info("配置{}：{} = {}", changeType, configKey, configMap.get(configKey));

            // 触发配置变更事件
            ConfigChangeEventPublisher.publish(appName, configKey, changeType);
        } catch (Exception e) {
            log.error("处理配置变化失败，路径：{}", configPath, e);
        }
    }

    // 获取配置
    public String getConfig(String key,String defaultValue){
        Map<String, String> configMap = configCache.get(appName);
        return configMap == null ? defaultValue : configMap.getOrDefault(key, defaultValue);
    }

    // 获取int型配置
    public Integer getIntConfig(String key,Integer defaultValue){
        String value = getConfig(key, null);
        return value == null ? defaultValue : Integer.parseInt(value);
    }



}
