package com.aopdemo.sales.controller;

import com.aopdemo.sales.security.UserContext;
import com.aopdemo.sales.service.AuditLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public String viewLogs(@RequestParam(defaultValue = "ALL") String status, Model model) {
        if (UserContext.getCurrentUser() == null) {
            return "redirect:/login";
        }
        model.addAttribute("activePage", "audit-logs");
        model.addAttribute("logs", auditLogService.findLogs(status));
        model.addAttribute("selectedStatus", status.toUpperCase());
        model.addAttribute("totalCount", auditLogService.countAll());
        model.addAttribute("successCount", auditLogService.countByStatus("SUCCESS"));
        model.addAttribute("deniedCount", auditLogService.countByStatus("ACCESS_DENIED"));
        model.addAttribute("errorCount", auditLogService.countByStatus("ERROR"));
        return "audit-logs";
    }
}
