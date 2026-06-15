package com.kelompok1.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Finance Dashboard API", version = "1.0", description = "API untuk Pencatatan Keuangan Kelompok 1"))
@SecurityScheme(name = "Bearer Authentication", type = SecuritySchemeType.HTTP, bearerFormat = "JWT", scheme = "bearer")
public class FinanceDashboardApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceDashboardApiApplication.class, args);
    }

}