package com.Shadows.orderservice.controller;

import com.Shadows.orderservice.Service.ProductServiceImp;
import com.Shadows.orderservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/order-service/")
public class DashboardController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ProductServiceImp productService;

    @Value("${gateway.url}")
    private String gatewayUrl;

    @GetMapping("/frontpage")
    public String frontpage(@RequestParam(value = "token", required = false) String token,
                            Model model) {
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);

        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            String username = jwtUtil.extractUsername(token);
            model.addAttribute("userRole", role);
            model.addAttribute("username", username);
            model.addAttribute("successMessage", "Login successful!");
        } else {
            model.addAttribute("userRole", "VISITOR");
        }

        // Fetch all products for visitor view
        model.addAttribute("products", productService.getAllProducts());

        return "frontpage";
    }

    @GetMapping("/dashboard/admin")
    public String adminDashboard(@RequestParam("token") String token,
                                 Model model) {
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);

        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            String username = jwtUtil.extractUsername(token);

            if ("ADMIN".equals(role)) {
                model.addAttribute("userRole", role);
                model.addAttribute("username", username);
                model.addAttribute("successMessage", "Login successful!");
                return "dashboard_admin";
            }
        }
        return "redirect:/order-service/frontpage";
    }

    @GetMapping("/dashboard/shop")
    public String shopDashboard(@RequestParam("token") String token,
                                Model model) {
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);

        try {
            if (token != null && jwtUtil.validateToken(token)) {
                String role = jwtUtil.extractRole(token);
                String username = jwtUtil.extractUsername(token);

                if ("SHOP".equals(role)) {
                    model.addAttribute("userRole", role);
                    model.addAttribute("username", username);
                    model.addAttribute("successMessage", "Login successful!");
                    return "dashboard_shop";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/order-service/frontpage?error=" + e.getMessage();
        }
        return "redirect:/order-service/frontpage";
    }

    @GetMapping("/dashboard/client")
    public String clientDashboard(@RequestParam("token") String token,
                                  Model model) {
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);

        try {
            if (token != null && jwtUtil.validateToken(token)) {
                String role = jwtUtil.extractRole(token);
                String username = jwtUtil.extractUsername(token);

                if ("CLIENT".equals(role)) {
                    model.addAttribute("userRole", role);
                    model.addAttribute("username", username);
                    model.addAttribute("successMessage", "Login successful!");

                    // Fetch all products for client view
                    model.addAttribute("products", productService.getAllProducts());
                    return "dashboard_client";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/order-service/frontpage?error=" + e.getMessage();
        }
        return "redirect:/order-service/frontpage";
    }

    @GetMapping("/logout")
    public String logout() {
        return "redirect:" + gatewayUrl + "/order-service/frontpage";
    }
}