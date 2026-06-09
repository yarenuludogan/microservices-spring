package com.turkcell.user_service;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
//8084
@RestController
public class UserController {
    @GetMapping("/hello")

    public String hello() {
        return "Hello User Service";
    }
}
