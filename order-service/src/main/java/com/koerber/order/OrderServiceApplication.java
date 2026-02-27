package com.koerber.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OrderServiceApplication {
    public static void main(String[] args) {
        // Diagnostic: print Java version and whether Lombok is present on the runtime classpath
        System.out.println("java.version=" + System.getProperty("java.version"));
        try {
            Class<?> cls = Class.forName("lombok.launch.Reflection");
            System.out.println("Lombok is present on the runtime classpath: " + cls.getName());
        } catch (ClassNotFoundException e) {
            System.out.println("Lombok NOT found on the runtime classpath.");
        }

        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
