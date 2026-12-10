package com.fridgeiq;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registrationPage() {
        return "redirect:/register.html";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password) {

        if (fullName.isBlank() ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            return "redirect:/register.html?error";
        }

        try {
            userService.registerUser(
                    fullName, email, password);

            return "redirect:/login.html?registered";

        } catch (IllegalArgumentException e) {
            return "redirect:/register.html?error";
        }
    }
}