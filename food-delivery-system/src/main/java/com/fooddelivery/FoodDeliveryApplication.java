package com.fooddelivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class FoodDeliveryApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodDeliveryApplication.class, args);
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║   🍕 美食外卖系统 Web 版已启动!            ║");
        System.out.println("║   访问: http://localhost:8080             ║");
        System.out.println("╚══════════════════════════════════════════╝\n");
    }
}
