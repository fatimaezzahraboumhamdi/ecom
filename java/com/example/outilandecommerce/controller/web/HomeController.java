package com.example.outilandecommerce.controller.web;

import com.example.outilandecommerce.entity.Category;
import com.example.outilandecommerce.entity.Product;
import com.example.outilandecommerce.service.CategoryService;
import com.example.outilandecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Collections;

@Controller
@RequiredArgsConstructor
@Slf4j
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Accueil - Outiland Technology");
        return "client/index"; // IMPORTANT: PAS "client/index"
    }

    @GetMapping("/products")
    public String products(
            @RequestParam(value = "category", required = false) Long categoryId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size,
            Model model) {

        log.info("Accès à la page produits - category: {}, search: {}, page: {}", categoryId, search, page);

        try {
            PageRequest pageRequest = PageRequest.of(page, size);
            Page<Product> productsPage;

            if (categoryId != null) {
                productsPage = productService.findByCategoryId(categoryId, pageRequest);
                model.addAttribute("selectedCategory", categoryId);
            } else if (search != null && !search.trim().isEmpty()) {
                productsPage = productService.searchByName(search, pageRequest);
                model.addAttribute("searchTerm", search);
            } else {
                productsPage = productService.findAllActive(pageRequest);
            }

            List<Category> categories = categoryService.findAll();

            model.addAttribute("productsPage", productsPage);
            model.addAttribute("products", productsPage.getContent());
            model.addAttribute("categories", categories);
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", productsPage.getTotalPages());
            model.addAttribute("title", "Nos Produits");

        } catch (Exception e) {
            log.error("Erreur lors du chargement des produits: {}", e.getMessage());
            model.addAttribute("error", "Erreur lors du chargement des produits");
            model.addAttribute("products", Collections.emptyList());
            model.addAttribute("categories", Collections.emptyList());
        }

        return "client/products"; // templates/client/products.html
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        log.info("Accès au détail produit - ID: {}", id);

        try {
            Product product = productService.findById(id);

            if (product == null) {
                return "redirect:/products?error=not-found";
            }

            PageRequest pageRequest = PageRequest.of(0, 4);
            Page<Product> relatedProducts = productService.findByCategoryIdAndIdNot(
                    product.getCategory().getId(), id, pageRequest);

            model.addAttribute("product", product);
            model.addAttribute("relatedProducts", relatedProducts.getContent());
            model.addAttribute("title", product.getName());

        } catch (Exception e) {
            log.error("Erreur lors du chargement du produit {}: {}", id, e.getMessage());
            return "redirect:/products?error=product-not-found";
        }

        return "client/product-detail"; // templates/client/product-detail.html
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("title", "Contact");
        return "client/contact"; // templates/client/contact.html
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("title", "À propos - Outiland Technology");
        return "client/about"; // templates/client/about.html
    }

    @GetMapping("/test")
    @ResponseBody
    public String test() {
        return "Le contrôleur fonctionne ✅";
    }
}