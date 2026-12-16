package com.aopdemo.sales.controller;

import com.aopdemo.sales.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardService.DashboardSummary summary = dashboardService.getSummary();
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("summary", summary);
        model.addAttribute("categoryLabels", summary.revenueByCategory().keySet());
        model.addAttribute("categoryValues", summary.revenueByCategory().values());
        return "dashboard";
    }
}
