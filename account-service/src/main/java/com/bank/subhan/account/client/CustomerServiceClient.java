package com.bank.subhan.account.client;

import com.bank.subhan.account.dto.CreateCustomerRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "customer-service", url = "${customer-service.url:http://localhost:8002}")
public interface CustomerServiceClient {

    @PostMapping("/customers/bank/internal/create-customer")
    String createCustomer(@RequestBody CreateCustomerRequest customerRequest);

    @PostMapping("/customers/internal/delete/{customerId}")
    void deleteCustomer(@PathVariable String customerId);
}
