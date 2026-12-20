package com.portfolio.grcportfolio.controller;

import com.portfolio.grcportfolio.service.AdminCredentialService;
import java.security.Principal;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * First-run admin setup (/admin/setup, public until a local credential file
 * exists) and authenticated password change (/admin/account).
 */
@Controller
@RequestMapping("/admin")
public class AdminCredentialController {

    private final AdminCredentialService credentials;

    public AdminCredentialController(AdminCredentialService credentials) {
        this.credentials = credentials;
    }

    @GetMapping("/setup")
    public String setupForm(Model model) {
        if (!credentials.isSetupAvailable()) {
            return "redirect:/admin/login";
        }
        model.addAttribute("username", credentials.suggestedUsername());
        return "admin/setup";
    }

    @PostMapping("/setup")
    public String setupSubmit(@RequestParam(required = false) String username,
                              @RequestParam(required = false) String password,
                              @RequestParam(required = false) String confirm,
                              Model model) {
        if (!credentials.isSetupAvailable()) {
            return "redirect:/admin/login";
        }
        List<String> errors = credentials.setup(username, password, confirm);
        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("username", username);
            return "admin/setup";
        }
        return "redirect:/admin/login?setup=done";
    }

    @GetMapping("/account")
    public String account(Principal principal, Model model) {
        model.addAttribute("username",
                principal != null ? principal.getName() : credentials.suggestedUsername());
        return "admin/account";
    }

    @PostMapping("/account")
    public String changePassword(@RequestParam(required = false) String currentPassword,
                                 @RequestParam(required = false) String newPassword,
                                 @RequestParam(required = false) String confirmPassword,
                                 Principal principal, Model model, RedirectAttributes ra) {
        List<String> errors = credentials.changePassword(currentPassword, newPassword, confirmPassword);
        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("username",
                    principal != null ? principal.getName() : credentials.suggestedUsername());
            return "admin/account";
        }
        ra.addFlashAttribute("success", "Password updated. Use the new password the next time you sign in.");
        return "redirect:/admin/account";
    }
}
