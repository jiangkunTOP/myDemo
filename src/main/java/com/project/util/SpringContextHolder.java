package com.project.util;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Spring上下文持有器
 * <p>
 * 用于在无法直接注入Bean的工具类或非Spring管理的类中获取Spring容器中的Bean。
 * 例如在SecurityUtils中获取UsersService。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Component
public class SpringContextHolder implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        SpringContextHolder.context = applicationContext;
    }

    /**
     * 根据类型获取Spring Bean
     *
     * @param clazz Bean的类型
     * @param <T>   泛型
     * @return Bean实例
     */
    public static <T> T getBean(Class<T> clazz) {
        return context.getBean(clazz);
    }
}
