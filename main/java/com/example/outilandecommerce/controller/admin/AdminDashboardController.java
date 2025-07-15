package com.example.outilandecommerce.controller.admin;

import com.example.outilandecommerce.entity.Order;
import com.example.outilandecommerce.entity.Product;
import com.example.outilandecommerce.service.OrderService;
import com.example.outilandecommerce.service.ProductService;
import com.example.outilandecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final ProductService productService;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalProducts = productService.count();
        long totalOrders = orderService.count();
        long totalUsers = userService.count();

        PageRequest pageRequest = PageRequest.of(0, 5);
        Page<Order> recentOrders = orderService.findAllOrderByCreatedAtDesc(pageRequest);

        List<Product> lowStockProducts = productService.findLowStockProducts(5);

        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("recentOrders", recentOrders.getContent());
        model.addAttribute("lowStockProducts", lowStockProducts);
        model.addAttribute("title", "Tableau de bord Admin");

        return "admin/dashboard";
    }
}