package com.config;

import org.apache.curator.framework.CuratorFramework;
import org.apache.curator.framework.CuratorFrameworkFactory;
import org.apache.curator.retry.ExponentialBackoffRetry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ZookeeperConfig {
    @Value("${zookeeper.address}")
    private String zkAddress;
    @Value("${zookeeper.sessionTimeout:5000}")
    private int sessionTimeout;
    @Value("${zookeeper.connectionTimeout:3000}")
    private int connectionTimeout;

    @Bean(initMethod = "start", destroyMethod = "close")
    public CuratorFramework curatorFramework() {
        // 重试策略：初始重试间隔1秒，最多重试3次
        ExponentialBackoffRetry retryPolicy = new ExponentialBackoffRetry(1000, 3);

        // 创建Curator客户端
        return CuratorFrameworkFactory.builder()
                .connectString(zkAddress)       // Zookeeper集群地址（如"127.0.0.1:2181,127.0.0.1:2182"）
                .sessionTimeoutMs(sessionTimeout)      // 会话超时时间
                .connectionTimeoutMs(connectionTimeout)// 连接超时时间
                .retryPolicy(retryPolicy)              // 重试策略
                .build();
    }
}
