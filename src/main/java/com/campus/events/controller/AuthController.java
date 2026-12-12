package com.campus.events.controller;

import com.campus.events.model.Role;
import com.campus.events.model.User;
import com.campus.events.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registrationForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email, @RequestParam String password, Model model) {
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        model.addAttribute("email", normalizedEmail);

        if (normalizedEmail.length() > 254 || !EMAIL.matcher(normalizedEmail).matches()) {
            model.addAttribute("error", "Enter a valid email address.");
            return "register";
        }
        if (password.codePointCount(0, password.length()) < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            model.addAttribute("error", "Use at least 8 characters and at most 72 UTF-8 bytes.");
            return "register";
        }

        try {
            users.save(new User(normalizedEmail, passwordEncoder.encode(password), Role.STUDENT));
        } catch (DataIntegrityViolationException exception) {
            if (users.findByEmail(normalizedEmail).isEmpty()) {
                throw exception;
            }
            model.addAttribute("error", "An account with that email already exists.");
            return "register";
        }

        return "redirect:/login?registered";
    }
}
