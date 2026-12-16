package com.aopdemo.sales.controller;

import com.aopdemo.sales.exception.BusinessException;
import com.aopdemo.sales.model.OrderStatus;
import com.aopdemo.sales.service.OrderService;
import com.aopdemo.sales.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final ProductService productService;

    public OrderController(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("activePage", "orders");
        model.addAttribute("orders", orderService.findAll());
        model.addAttribute("products", productService.findAll());
        model.addAttribute("statuses", OrderStatus.values());
        return "orders";
    }

    @PostMapping
    public String create(@RequestParam String customerName,
                         @RequestParam(required = false) String customerPhone,
                         @RequestParam Long productId,
                         @RequestParam Integer quantity,
                         RedirectAttributes redirectAttributes) {
        try {
            var created = orderService.createOrder(customerName, customerPhone, productId, quantity);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Tạo đơn hàng " + created.getOrderCode() + " thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam OrderStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, status);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã chuyển trạng thái đơn hàng sang: " + status.getDisplayName());
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.deleteOrder(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa đơn hàng thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/orders";
    }
}
