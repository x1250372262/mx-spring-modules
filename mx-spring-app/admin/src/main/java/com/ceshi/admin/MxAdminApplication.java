package com.ceshi.admin;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableAdminServer
public class MxAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(MxAdminApplication.class, args);
    }
}
