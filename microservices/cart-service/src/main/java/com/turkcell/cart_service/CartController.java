package com.turkcell.cart_service;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
//her birine kendi yaml dosyasında port veriyoruz, servicler ayrı ayrı ayağa kalktığında (http://localhost:8081/hello) portunda çalışıyor
@RestController
public class CartController {
    @GetMapping("/hello")

    public String hello() {
        return "Hello Cart Service";
    }
}
