package com.renoxa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Renoxa Chat — Real-Time Messaging Platform
 * Built by TheRJHub
 */
@SpringBootApplication
public class RenoxaChatApplication {
    public static void main(String[] args) {
        SpringApplication.run(RenoxaChatApplication.class, args);
        System.out.println("""
            
            ██████╗ ███████╗███╗   ██╗ ██████╗ ██╗  ██╗ █████╗ 
            ██╔══██╗██╔════╝████╗  ██║██╔═══██╗╚██╗██╔╝██╔══██╗
            ██████╔╝█████╗  ██╔██╗ ██║██║   ██║ ╚███╔╝ ███████║
            ██╔══██╗██╔══╝  ██║╚██╗██║██║   ██║ ██╔██╗ ██╔══██║
            ██║  ██║███████╗██║ ╚████║╚██████╔╝██╔╝ ██╗██║  ██║
            ╚═╝  ╚═╝╚══════╝╚═╝  ╚═══╝ ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝
            
            🚀 Renoxa Chat Server Started!
            📡 WebSocket: ws://localhost:8080/ws-renoxa
            🌐 API Base:  http://localhost:8080/api
            👤 By: TheRJHub
            """);
    }
}
