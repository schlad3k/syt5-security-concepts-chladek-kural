package com.windpark.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.stream.Collectors;

@Controller
public class WindparkController {

    @Value("${windpark.authentication.mode}")
    private String authMode;

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("authMode", authMode);
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal Object principal, 
                           Authentication authentication, 
                           Model model) {
        if (principal instanceof OAuth2User) {
            // OAuth2 User
            OAuth2User oauth2User = (OAuth2User) principal;
            model.addAttribute("name", oauth2User.getAttribute("name"));
            model.addAttribute("email", oauth2User.getAttribute("email"));
            model.addAttribute("picture", oauth2User.getAttribute("picture"));
            model.addAttribute("authType", "OAuth2");
        } else if (authentication != null && authentication.isAuthenticated()) {
            // LDAP/AD User
            model.addAttribute("username", authentication.getName());
            model.addAttribute("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));
            model.addAttribute("authType", "Active Directory");
        }
        return "dashboard";
    }

    @GetMapping("/windpark-data")
    public String windparkData(@AuthenticationPrincipal Object principal,
                              Authentication authentication,
                              Model model) {
        if (principal instanceof OAuth2User) {
            OAuth2User oauth2User = (OAuth2User) principal;
            model.addAttribute("username", oauth2User.getAttribute("name"));
        } else if (authentication != null) {
            model.addAttribute("username", authentication.getName());
        }
        return "windpark-data";
    }

    @GetMapping("/user/data")
    public String userData(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("message", "Willkommen im Benutzerbereich");
        }
        return "user-area";
    }

    @GetMapping("/admin/panel")
    public String adminPanel(Authentication authentication, Model model) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("message", "Willkommen im Administratorbereich");
        }
        return "admin-area";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}


