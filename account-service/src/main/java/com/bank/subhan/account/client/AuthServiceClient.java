package com.bank.subhan.account.client;

import com.bank.subhan.account.dto.RegisterUserRequest;
import com.bank.subhan.account.dto.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "auth-service", url = "${auth-service.url:http://localhost:8001}")
public interface AuthServiceClient {

    @PostMapping("/auth/bank/api/register")
    UserResponseDto registerUser(@RequestBody RegisterUserRequest request);



    @PostMapping("/auth/bank/internal/delete/{userId}")
    void deleteUser(@PathVariable String userId);
}

