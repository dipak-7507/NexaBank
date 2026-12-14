package com.nexbank.account.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.nexbank.account.dto.CustomerSummary;

/**
 * Calls customer-service by its Eureka name. No hardcoded host or port.
 */
@FeignClient(name = "customer-service")
public interface CustomerClient {

    @GetMapping("/api/v1/customers/me")
    CustomerSummary me();
}
