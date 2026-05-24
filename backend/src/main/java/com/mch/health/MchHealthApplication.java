package com.mch.health;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 妇幼健康信息管理系统主启动类
 * 
 * @author MCH Health System
 * @version 1.0.0
 */
@SpringBootApplication
public class MchHealthApplication {

    public static void main(String[] args) {
        SpringApplication.run(MchHealthApplication.class, args);
        System.out.println("====================================");
        System.out.println("  妇幼健康信息管理系统启动成功！");
        System.out.println("  访问地址: http://localhost:8080/api");
        System.out.println("====================================");
    }
}
