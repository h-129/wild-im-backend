package cn.okcl.im.utils;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

/**
 * Spring上下文工具类
 */
@Component
public class SpringContextUtil implements ApplicationContextAware {
    /**
     * Spring上下文实例
     */
    private static ApplicationContext applicationContext;

    /**
     * 获取Spring上下文中的Bean
     *
     * @param clazz Bean类
     * @param <T>   Bean类型
     * @return Bean实例对象
     */
    public static <T> T getBean(Class<T> clazz) {
        return applicationContext.getBean(clazz);
    }

    /**
     * 设置Spring上下文
     *
     * @param applicationContext Spring上下文
     * @throws BeansException 异常对象
     */
    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        SpringContextUtil.applicationContext = applicationContext;
    }
}
