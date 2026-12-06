package com.jtspringproject.JtSpringProject.controller;

import java.util.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.jtspringproject.JtSpringProject.models.Product;
import com.jtspringproject.JtSpringProject.services.productService;

@Controller
public class CartController {
    private final productService products;
    public CartController(productService products) { this.products = products; }

    @SuppressWarnings("unchecked")
    private Map<Integer,Integer> cart(HttpSession session) {
        synchronized (session) {
            Map<Integer,Integer> items = (Map<Integer,Integer>) session.getAttribute("shoppingCart");
            if (items == null) {
                items = new LinkedHashMap<>();
                session.setAttribute("shoppingCart", items);
            }
            return items;
        }
    }

    @PostMapping("/cart/add")
    public String add(@RequestParam("id") int id, HttpSession session, RedirectAttributes flash) {
        synchronized (session) {
            Product p = products.getProduct(id);
            Map<Integer,Integer> items = cart(session);
            int count = items.getOrDefault(id, 0);
            if (p == null || count >= p.getQuantity()) {
                flash.addFlashAttribute("msg", "Product unavailable or stock limit reached.");
            } else {
                items.put(id, count + 1);
            }
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String update(@RequestParam("id") int id, @RequestParam("quantity") int quantity,
                         HttpSession session, RedirectAttributes flash) {
        synchronized (session) {
            Map<Integer,Integer> items = cart(session);
            Product p = products.getProduct(id);
            if (quantity == 0) items.remove(id);
            else if (items.containsKey(id) && p != null && quantity > 0 && quantity <= p.getQuantity())
                items.put(id, quantity);
            else flash.addFlashAttribute("msg", "Invalid quantity or insufficient stock.");
        }
        return "redirect:/cart";
    }

    @PostMapping("/cart/delete")
    public String remove(@RequestParam("id") int id, HttpSession session) {
        synchronized (session) { cart(session).remove(id); }
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String view(HttpSession session, Model model) {
        populate(session, model);
        return "cartproduct";
    }

    @GetMapping("/buy")
    public String checkout(HttpSession session, Model model) {
        populate(session, model);
        return "buy";
    }

    private void populate(HttpSession session, Model model) {
        List<Map<String,Object>> rows = new ArrayList<>();
        long total = 0;
        synchronized (session) {
            for (Map.Entry<Integer,Integer> entry : cart(session).entrySet()) {
                Product p = products.getProduct(entry.getKey());
                if (p == null) continue;
                long subtotal = (long) p.getPrice() * entry.getValue();
                Map<String,Object> row = new HashMap<>();
                row.put("id", p.getId()); row.put("name", p.getName());
                row.put("price", p.getPrice()); row.put("quantity", entry.getValue());
                row.put("stock", p.getQuantity()); row.put("subtotal", subtotal);
                rows.add(row); total += subtotal;
            }
        }
        model.addAttribute("items", rows);
        model.addAttribute("total", total);
    }
}
