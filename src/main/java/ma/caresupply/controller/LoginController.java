package ma.caresupply.controller;

import ma.caresupply.config.SecurityConfig;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/")
    public String accueil(Authentication authentication) {
        return "redirect:" + SecurityConfig.dashboardUrlFor(authentication);
    }

    @GetMapping("/login")
    public String afficherLogin() {
        return "login";
    }
}
