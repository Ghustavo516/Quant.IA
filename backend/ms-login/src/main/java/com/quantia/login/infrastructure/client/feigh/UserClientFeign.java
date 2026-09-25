package com.quantia.login.infrastructure.client.feigh;

import com.quantia.login.infrastructure.client.dto.UserRequest;
import com.quantia.login.infrastructure.client.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-usuario", url = "${usuario.service.url}")
public interface UserClientFeign {

    @PostMapping("/users")
    void createUser(@RequestBody UserRequest requestDTO);

    @GetMapping("/users/username/{username}")
    UserResponse getUserByUsername(@PathVariable("username") String username);
}
