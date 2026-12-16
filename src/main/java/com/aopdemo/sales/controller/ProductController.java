package com.aopdemo.sales.controller;

import com.aopdemo.sales.exception.BusinessException;
import com.aopdemo.sales.model.Product;
import com.aopdemo.sales.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       Model model) {
        model.addAttribute("activePage", "products");
        model.addAttribute("products", productService.search(keyword, category));
        model.addAttribute("categories", productService.findAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("newProduct", new Product());
        return "products";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("newProduct") Product product,
                         BindingResult bindingResult,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Dữ liệu sản phẩm không hợp lệ. Vui lòng kiểm tra lại.");
            return "redirect:/products";
        }
        try {
            productService.createProduct(product);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã thêm sản phẩm '" + product.getName() + "' thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/products";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @ModelAttribute Product updated,
                         RedirectAttributes redirectAttributes) {
        try {
            productService.updateProduct(id, updated);
            redirectAttributes.addFlashAttribute("successMessage", "Đã cập nhật sản phẩm thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/products";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm thành công!");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/products";
    }
}
