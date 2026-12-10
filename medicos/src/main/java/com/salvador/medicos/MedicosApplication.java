package com.salvador.medicos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {
        "com.salvador.medicos",
        "com.salvador.commons"
})
@EnableFeignClients(basePackages = {
        "com.salvador.commons.clients"
})
public class MedicosApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicosApplication.class, args);
    }
}