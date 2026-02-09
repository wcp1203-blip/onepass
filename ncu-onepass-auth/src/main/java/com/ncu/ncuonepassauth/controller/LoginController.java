package com.ncu.ncuonepassauth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 🔑 登入頁面控制器
 * 處理登入頁面的顯示
 */
@Controller
public class LoginController {

    /**
     * 顯示登入頁面
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * 顯示首頁 (登入成功後)
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }
}
