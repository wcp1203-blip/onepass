package com.ncu.ncuonepassauth.controller;

import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 🔐 OAuth2 同意頁面控制器
 * 用於显示使用者授權確認頁面
 */
@Controller
public class OAuth2ConsentController {

    private final OAuth2AuthorizationConsentService authorizationConsentService;

    public OAuth2ConsentController(OAuth2AuthorizationConsentService authorizationConsentService) {
        this.authorizationConsentService = authorizationConsentService;
    }

    /**
     * 显示 OAuth2 同意授權頁面
     */
    @GetMapping("/oauth2/consent")
    public String consent(HttpServletRequest request, Model model) {
        // 從 URL 參數獲取 client_id
        String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
        String state = request.getParameter(OAuth2ParameterNames.STATE);
        String scopes = request.getParameter(OAuth2ParameterNames.SCOPE);
        String redirectUri = request.getParameter(OAuth2ParameterNames.REDIRECT_URI);
        String responseType = request.getParameter(OAuth2ParameterNames.RESPONSE_TYPE);

        // 將這些資訊傳到前端模板
        model.addAttribute("clientId", clientId);
        model.addAttribute("state", state);
        model.addAttribute("scope", scopes);
        model.addAttribute("redirectUri", redirectUri);
        model.addAttribute("responseType", responseType);
        
        // 分解 scope（多個 scope 用空格分隔）
        if (scopes != null && !scopes.isEmpty()) {
            model.addAttribute("scopes", scopes.split(" "));
        }

        // 應用程式名稱（可從 clientId 推導或從資料庫讀取）
        model.addAttribute("clientName", "中央選課小幫手");
        
        // 目前登入的使用者
        model.addAttribute("principalName", 
            request.getUserPrincipal() != null ? request.getUserPrincipal().getName() : "Unknown");

        return "oauth2-consent";
    }
}
