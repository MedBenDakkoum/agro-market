package com.Shadows.orderservice.Service;

import com.Shadows.orderservice.model.Order;
import com.Shadows.orderservice.model.Product;
import com.Shadows.orderservice.model.ProductStatus;
import com.Shadows.orderservice.repository.OrderRepository;
import com.Shadows.orderservice.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderServiceImp implements OrderService{
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Override
    @Transactional
    public Order createOrder(Order order) {
        if (order == null || order.getProducts() == null || order.getProducts().isEmpty()) {
            throw new IllegalArgumentException("Order is empty");
        }

        // Comptabiliser les quantités demandées par produit (si le panier contient plusieurs fois le même produit)
        Map<Long, Integer> requestedByProductId = new LinkedHashMap<>();
        for (Product p : order.getProducts()) {
            if (p == null || p.getId() == null) continue;
            requestedByProductId.merge(p.getId(), 1, Integer::sum);
        }

        List<Product> managedProducts = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : requestedByProductId.entrySet()) {
            Long productId = entry.getKey();
            int requestedQty = entry.getValue();

            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new IllegalStateException("Product not found: " + productId));

            int currentQty = product.getQuantity() == null ? 0 : product.getQuantity();
            if (currentQty < requestedQty) {
                throw new IllegalStateException(
                        "Insufficient stock for product " + productId + ": requested=" + requestedQty + ", available=" + currentQty
                );
            }

            int newQty = currentQty - requestedQty;
            product.setQuantity(newQty);
            product.setStatus(newQty <= 0 ? ProductStatus.OUT_OF_STOCK : ProductStatus.AVAILABLE);
            managedProducts.add(product);
        }

        // Remplacer par des entités managées (évite les soucis d'entités détachées)
        order.setProducts(managedProducts);

        return orderRepository.save(order);
    }

    @Override
    public List<Order> getOrders() {
        return orderRepository.findAll();

    }

    @Override
    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);

    }

    @Override
    public Order updateOrder(Order order) {
        return orderRepository.save(order);
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id) ;

    }

    @Override
    public List<Order> getOrdersByUsername(String username) {
        return orderRepository.findByUsername(username);
    }

    @Override
    public List<Order> getOrdersByProductOwner(String username) {
        return orderRepository.findOrdersByProductOwner(username);
    }

    @Override
    public void updateOrderStatus(Long id, String status) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isPresent()) {
            Order o = order.get();
            o.setStatus(status);
            orderRepository.save(o);
        }
    }
}