package com.Shadows.orderservice.controller;

import com.Shadows.orderservice.util.JwtUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ui.Model;
import com.Shadows.orderservice.model.Order;
import com.Shadows.orderservice.Service.OrderServiceImp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;



@Controller
@RequestMapping("/order-service")
public class OrderController {

    @Autowired
    private OrderServiceImp orderService;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${gateway.url}")
    private String gatewayUrl;

    @RequestMapping("/allorder")
    public String allOrders(Model model, @RequestParam("token") String token){
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);
        List<Order> listOrders;

        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            String username = jwtUtil.extractUsername(token);
            model.addAttribute("userRole", role);
            model.addAttribute("username", username);

            if ("CLIENT".equals(role)) {
                listOrders = orderService.getOrdersByUsername(username);
            } else if ("ADMIN".equals(role)) {
                listOrders = orderService.getOrders();
            } else {
                listOrders = orderService.getOrdersByProductOwner(username);
            }
        } else {
            listOrders = orderService.getOrders();
        }

        model.addAttribute("listOrders", listOrders);
        return "List_orders";
    }


    @RequestMapping("/send/{id}")
    public String sendOrder(@PathVariable Long id, @RequestParam("token") String token) {
        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            if (!"CLIENT".equals(role)) {
                java.util.Optional<Order> orderOpt = orderService.getOrderById(id);
                if (orderOpt.isPresent() && "PAID".equals(orderOpt.get().getStatus())) {
                    orderService.updateOrderStatus(id, "SHIPPED");
                }
            }
        }
        return "redirect:"+gatewayUrl+"/order-service/allorder?token=" + token;
    }

    @RequestMapping("/cancel/{id}")
    public String cancelOrder(@PathVariable Long id, @RequestParam("token") String token,Model model) {

        if (token != null && jwtUtil.validateToken(token)) {
             orderService.updateOrderStatus(id, "CANCELLED");
             model.addAttribute("token", token);
        }
        return "redirect:"+gatewayUrl+"/order-service/allorder?token=" + token;
    }

    @RequestMapping(value = "/api/orders/{id}/status", method = {RequestMethod.POST, RequestMethod.GET})
    @org.springframework.web.bind.annotation.ResponseBody
    public String updateOrderStatusApi(@PathVariable Long id, @RequestParam String status) {
        orderService.updateOrderStatus(id, status);
        return "Status updated";
    }

    @GetMapping("/api/orders/{id}/seller-amounts")
    @org.springframework.web.bind.annotation.ResponseBody
    public Map<String, Double> getSellerAmounts(@PathVariable Long id) {
        Order order = orderService.getOrderById(id)
                .orElseThrow(() -> new IllegalStateException("Order not found: " + id));

        Map<String, Double> amounts = new LinkedHashMap<>();
        if (order.getProducts() == null) {
            return amounts;
        }

        order.getProducts().forEach(p -> {
            if (p == null || p.getAddedBy() == null || p.getPrice() == null) {
                return;
            }
            amounts.merge(p.getAddedBy(), p.getPrice(), Double::sum);
        });

        return amounts;
    }
}