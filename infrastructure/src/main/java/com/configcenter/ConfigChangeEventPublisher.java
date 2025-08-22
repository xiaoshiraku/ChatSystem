package com.configcenter;

import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.stereotype.Component;

@Component
public class ConfigChangeEventPublisher implements ApplicationEventPublisherAware {
    private static ApplicationEventPublisher publisher;


    /**
     * Set the ApplicationEventPublisher that this object runs in.
     * <p>Invoked after population of normal bean properties but before an init
     * callback like InitializingBean's afterPropertiesSet or a custom init-method.
     * Invoked before ApplicationContextAware's setApplicationContext.
     *
     * @param applicationEventPublisher event publisher to be used by this object
     */
    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        ConfigChangeEventPublisher.publisher = publisher;
    }

    public static void publish (String appName,String ConfigKey,String changeType){
        if(publisher != null){
            publisher.publishEvent(new ConfigChangeEvent(appName, ConfigKey, changeType));
        }
    }


    public static class ConfigChangeEvent extends ApplicationEvent {
        private final String appName;
        private final String configKey;
        private final String changeType;

        public ConfigChangeEvent(String appName, String configKey, String changeType) {
            super(appName);
            this.appName = appName;
            this.configKey = configKey;
            this.changeType = changeType;
        }

        // getter方法
        public String getAppName() { return appName; }
        public String getConfigKey() { return configKey; }
        public String getChangeType() { return changeType; }
    }
}
