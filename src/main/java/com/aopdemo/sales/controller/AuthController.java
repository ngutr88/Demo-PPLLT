package com.aopdemo.sales.controller;

import com.aopdemo.sales.exception.BusinessException;
import com.aopdemo.sales.security.UserContext;
import com.aopdemo.sales.security.UserSession;
import com.aopdemo.sales.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home() {
        return UserContext.getCurrentUser() != null ? "redirect:/dashboard" : "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        if (UserContext.getCurrentUser() != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        try {
            UserSession userSession = authService.login(username, password);
            session.setAttribute(UserContext.SESSION_ATTR, userSession);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Chào mừng " + userSession.getFullName() + " (" + userSession.getRole().getDisplayName() + ")!");
            return "redirect:/dashboard";
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        if (UserContext.getCurrentUser() != null) {
            return "redirect:/dashboard";
        }
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String fullName,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        try {
            authService.register(username, password, fullName);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đăng ký thành công tài khoản '" + username + "' với quyền Nhân viên (STAFF). Vui lòng đăng nhập.");
            return "redirect:/login";
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("fullName", fullName);
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        UserContext.clear();
        redirectAttributes.addFlashAttribute("successMessage", "Bạn đã đăng xuất khỏi hệ thống.");
        return "redirect:/login";
    }
}
