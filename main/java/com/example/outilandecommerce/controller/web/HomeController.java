package com.example.outilandecommerce.web;

import com.example.outilandecommerce.entity.Category;
import com.example.outilandecommerce.entity.Product;
import com.example.outilandecommerce.service.CategoryService;
import com.example.outilandecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String home(Model model) {
        PageRequest pageRequest = PageRequest.of(0, 8);
        Page<Product> featuredProducts = productService.findAllActive(pageRequest);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("products", featuredProducts.getContent());
        model.addAttribute("categories", categories);
        model.addAttribute("title", "Accueil - Outiland Technology");

        return "client/index";
    }

    @GetMapping("/products")
    public String products(
            @RequestParam(value = "category", required = false) Long categoryId,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "12") int size,
            Model model) {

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

        return "client/products";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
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

        return "client/product-detail";
    }
}