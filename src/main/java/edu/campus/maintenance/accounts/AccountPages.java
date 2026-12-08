package edu.campus.maintenance.accounts;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AccountPages {
    private final AccountService accounts;
    public AccountPages(AccountService accounts) { this.accounts = accounts; }

    @GetMapping("/")
    public String home(Authentication auth) {
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "redirect:/admin/requests" : "redirect:/student/requests";
    }
    @GetMapping("/login") public String login() { return "account/login"; }
    @GetMapping("/register") public String register(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "account/register";
    }
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult result) {
        if (result.hasErrors()) return "account/register";
        try { accounts.register(form); }
        catch (IllegalArgumentException ex) {
            result.reject("registration", ex.getMessage());
            return "account/register";
        }
        return "redirect:/login?registered";
    }
}
