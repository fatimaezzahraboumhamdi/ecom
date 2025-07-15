package com.example.outilandecommerce.controller.admin;

import com.example.outilandecommerce.dto.ProductDto;
import com.example.outilandecommerce.entity.Category;
import com.example.outilandecommerce.entity.Product;
import com.example.outilandecommerce.service.CategoryService;
import com.example.outilandecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/products")
    public String manageProducts(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Product> productsPage = productService.findAll(pageRequest);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("productsPage", productsPage);
        model.addAttribute("products", productsPage.getContent());
        model.addAttribute("categories", categories);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productsPage.getTotalPages());
        model.addAttribute("productDto", new ProductDto());
        model.addAttribute("title", "Gestion des produits");

        return "admin/products";
    }

    @PostMapping("/products")
    public String createProduct(@Valid @ModelAttribute ProductDto productDto,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur dans les données du produit");
            return "redirect:/admin/products";
        }

        try {
            productService.createProduct(productDto);
            redirectAttributes.addFlashAttribute("successMessage", "Produit créé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la création: " + e.getMessage());
        }

        return "redirect:/admin/products";
    }

    @PostMapping("/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Produit supprimé avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la suppression");
        }

        return "redirect:/admin/products";
    }
}