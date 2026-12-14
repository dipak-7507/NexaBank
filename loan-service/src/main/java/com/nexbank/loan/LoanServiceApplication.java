package com.nexbank.loan;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.nexbank.loan.config.JwtProperties;
import com.nexbank.loan.config.LoanProperties;

@SpringBootApplication
@EnableConfigurationProperties({JwtProperties.class, LoanProperties.class})
public class LoanServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoanServiceApplication.class, args);
    }
}
