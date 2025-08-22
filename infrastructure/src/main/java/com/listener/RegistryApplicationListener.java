package com.listener;


import com.reigistercenter.ServiceRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

@Component
public class RegistryApplicationListener implements ApplicationListener<ContextRefreshedEvent> {
   @Autowired
    private ServiceRegistry serviceRegistry;
    private boolean isRegistered = false; // 标记是否已注册
    /**
     * 处理启动事件，注册服务
     *
     * @param event the event to respond to
     */
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (!isRegistered) { // 仅执行一次
            try {
                serviceRegistry.register();
                isRegistered = true; // 注册成功后标记为已执行
            } catch (Exception e) {
                throw new RuntimeException("服务注册失败", e);
            }
        }
    }

}
