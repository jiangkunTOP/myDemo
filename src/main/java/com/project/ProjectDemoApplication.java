package com.project;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableAsync;

import java.net.InetAddress;

/**
 * 大华设备控制 Demo 应用入口
 * <p>
 * 基于 Spring Boot 3 + MyBatis-Plus + JWT + 大华SDK 构建的设备管理参考示例。
 * 启动成功后可通过 http://localhost:8088/doc.html 访问Knife4j接口文档。
 * <p>
 * 功能特性：
 * <ul>
 *   <li>大华SDK设备初始化、登录/退出、状态查询</li>
 *   <li>设备远程抓拍、重启</li>
 *   <li>JWT鉴权（除登录接口外，所有业务接口需携带Token）</li>
 *   <li>操作日志自动记录（@LogOperation注解）</li>
 *   <li>全链路追踪（traceId）</li>
 *   <li>统一返回格式</li>
 * </ul>
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Slf4j
@SpringBootApplication
@EnableAsync  // 开启异步支持（用于操作日志异步写入）
public class ProjectDemoApplication {

    @Value("${server.port}")
    private String serverPort;

    public static void main(String[] args) {
        SpringApplication.run(ProjectDemoApplication.class, args);
    }

    /**
     * 应用启动完成后打印访问地址
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        try {
            String hostAddress = InetAddress.getLocalHost().getHostAddress();

            log.info("================================================================");
            log.info("          ✨✨✨ 启动成功 ✨✨✨          ");
            log.info("================================================================");
            log.info("本地访问:   http://localhost:{}/doc.html", serverPort);
            log.info("网络访问:   http://{}:{}/doc.html", hostAddress, serverPort);
            log.info("登录测试:   POST http://localhost:{}/api/login", serverPort);
            log.info("默认账号:   admin / 123456");
            log.info("================================================================");
        } catch (Exception e) {
            log.error("获取本机IP失败", e);
        }
    }
}
