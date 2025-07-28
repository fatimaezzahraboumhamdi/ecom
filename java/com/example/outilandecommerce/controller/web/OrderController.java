package com.example.outilandecommerce.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class OrderController {

    @GetMapping("/checkout")
    public String checkout(Model model) {
        model.addAttribute("title", "Finaliser ma commande");
        return "client/checkout";
    }
}