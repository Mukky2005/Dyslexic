package com.akuralearn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * BrightBud - AI-Powered Dyslexia Support System
 * Spring Boot 4.0.2 | Java 21
 * 
 * Main application class
 */
@SpringBootApplication
@EnableCaching
@EnableJpaAuditing
public class BrightBudApplication {

    public static void main(String[] args) {
        SpringApplication.run(BrightBudApplication.class, args);

        System.out.println("""

                ╔═══════════════════════════════════════════════════════════╗
                ║                                                           ║
                ║                🎓 BrightBud Server Started 🎓             ║
                ║                                                           ║
                ║  Framework: Spring Boot 4.0.2                             ║
                ║  Java Version: 21 (LTS)                                   ║
                ║  Server: http://localhost:8080                            ║
                ║  API Docs: http://localhost:8080/swagger-ui.html          ║
                ║                                                           ║
                ║  Product: BrightBud - Educational Support System          ║
                ║                                                           ║
                ╚═══════════════════════════════════════════════════════════╝

                """);
    }
}
