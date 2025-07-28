package com.example.outilandecommerce.web;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@RequiredArgsConstructor
public class CartController {

    @GetMapping("/cart")
    public String cart(Model model, HttpSession session) {
        // Récupérer le panier depuis la session
        // Object cart = session.getAttribute("cart");

        model.addAttribute("title", "Mon Panier - Outiland Technology");
        model.addAttribute("cartItemCount", 0); // Placeholder pour le compteur

        return "client/cart"; // templates/client/cart.html
    }

    @PostMapping("/cart/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            // Logique d'ajout au panier
            // CartService.addToCart(productId, quantity, session);

            redirectAttributes.addFlashAttribute("success", "Produit ajouté au panier avec succès !");
            return "redirect:/cart";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'ajout au panier");
            return "redirect:/product/" + productId;
        }
    }

    @PostMapping("/cart/update")
    public String updateCartItem(
            @RequestParam Long productId,
            @RequestParam int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            // Logique de mise à jour de la quantité
            // CartService.updateQuantity(productId, quantity, session);

            redirectAttributes.addFlashAttribute("success", "Quantité mise à jour !");
            return "redirect:/cart";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la mise à jour");
            return "redirect:/cart";
        }
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(
            @RequestParam Long productId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        try {
            // Logique de suppression du produit
            // CartService.removeFromCart(productId, session);

            redirectAttributes.addFlashAttribute("success", "Produit supprimé du panier");
            return "redirect:/cart";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression");
            return "redirect:/cart";
        }
    }

    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            // Logique de vidage du panier
            // CartService.clearCart(session);

            redirectAttributes.addFlashAttribute("success", "Panier vidé avec succès");
            return "redirect:/cart";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors du vidage du panier");
            return "redirect:/cart";
        }
    }

    @GetMapping("/cart/count")
    @ResponseBody
    public int getCartItemCount(HttpSession session) {
        // Retourner le nombre d'articles dans le panier
        // return CartService.getCartItemCount(session);
        return 0; // Placeholder
    }

    @PostMapping("/cart/add-ajax")
    @ResponseBody
    public String addToCartAjax(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session) {

        try {
            // Logique d'ajout au panier via AJAX
            // CartService.addToCart(productId, quantity, session);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }
}