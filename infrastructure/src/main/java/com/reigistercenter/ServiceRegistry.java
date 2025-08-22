package com.reigistercenter;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.utils.ZKPaths;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.InetAddress;

import org.apache.zookeeper.CreateMode;
@Component
public class ServiceRegistry {
    private static final String BASE_PATH = "/services";

    @Autowired
    private CuratorFramework curatorFramework;

    @Value("${spring.application.name}")
    private String serviceName;
    @Value("${server.port}")
    private int servicePort;


    // 服务注册
    public void register() throws Exception {
        // 创建服务节点
        String ServicePath = ZKPaths.makePath(BASE_PATH,serviceName);
        if (curatorFramework.checkExists().forPath(ServicePath)==null){
            curatorFramework.create().creatingParentsIfNeeded().forPath(ServicePath);
        }
        // 创建服务实例节点
        String hostAddress = InetAddress.getLocalHost().getHostAddress();
        String instanceId = hostAddress + ":" + servicePort;
        String instancePath = ZKPaths.makePath(ServicePath,instanceId);

        String instanceData = "{\"weight\":1,\"version\":\"1.0.0\"}";
        curatorFramework.create().withMode(CreateMode.EPHEMERAL);
        System.out.printf("服务注册成功：%s -> %s%n", serviceName, instancePath);
    }
}
