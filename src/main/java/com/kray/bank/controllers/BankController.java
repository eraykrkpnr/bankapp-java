package com.kray.bank.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping("/api/bank")
public class BankController {
    @GetMapping("/balance")
    public String getBalance() {
        return "Your balance is $1000";
    }
}
