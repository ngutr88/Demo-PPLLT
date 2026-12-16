package com.aopdemo.sales.controller;

import com.aopdemo.sales.exception.AccessDeniedException;
import com.aopdemo.sales.security.UserContext;
import com.aopdemo.sales.security.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute("currentUser")
    public UserSession currentUser() {
        return UserContext.getCurrentUser();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex,
                                     HttpServletRequest request,
                                     RedirectAttributes redirectAttributes) {
        UserSession user = UserContext.getCurrentUser();
        redirectAttributes.addFlashAttribute("aopErrorMessage", ex.getMessage());
        if (user == null) {
            return "redirect:/login";
        }
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isBlank() && !referer.contains("/login")) {
            return "redirect:" + referer;
        }
        return "redirect:/dashboard";
    }
}
