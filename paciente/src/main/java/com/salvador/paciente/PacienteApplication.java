package com.salvador.paciente;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {
        "com.salvador.paciente",
        "com.salvador.commons"
})
@EnableFeignClients(basePackages = {
        "com.salvador.commons.clients"
})
public class PacienteApplication {

    public static void main(String[] args) {
        SpringApplication.run(PacienteApplication.class, args);
    }
}