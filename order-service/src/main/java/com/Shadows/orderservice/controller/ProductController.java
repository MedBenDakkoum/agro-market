package com.Shadows.orderservice.controller;

import com.Shadows.orderservice.dto.ProductDTO;
import com.Shadows.orderservice.dto.EnrichedProductDTO;
import com.Shadows.orderservice.dto.ProductRequest;
import com.Shadows.orderservice.exception.BlockchainValidationException;
import com.Shadows.orderservice.model.Category;
import com.Shadows.orderservice.model.Product;
import com.Shadows.orderservice.model.ProductStatus;
import com.Shadows.orderservice.Service.ProductService;
import com.Shadows.orderservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.sql.Date;
import java.util.List;

@Controller
public class ProductController {
    @Autowired
    private ProductService productService;

    @Autowired
    private JwtUtil jwtUtil;

    @org.springframework.beans.factory.annotation.Value("${gateway.url}")
    private String gatewayUrl;

    @RequestMapping("/order-service/addProduct")
    public String addProduct(@RequestParam("token") String token,
                             Model model) {
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);

        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            String username = jwtUtil.extractUsername(token);


            // Vérifier que l'utilisateur est SHOP ou ADMIN
            if ("SHOP".equals(role) || "ADMIN".equals(role)) {
                model.addAttribute("userRole", role);
                model.addAttribute("username", username);


                Product product = new Product();
                model.addAttribute("productform", product);
                model.addAttribute("categories", Category.values());
                return "new_product";
            } else {
                // Rediriger avec message d'erreur si non autorisé
                return "redirect:/order-service/frontpage?error=Accès non autorisé pour ajouter des produits";
            }
        }
        return "redirect:/order-service/frontpage?error=Token invalide ou expiré";
    }

    @RequestMapping("/order-service/edit/{id}")
    public String editProduct(@PathVariable("id") Long id,
                              @RequestParam("token") String token,
                              Model model) {
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);

        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            String username = jwtUtil.extractUsername(token);

            // Vérifier les permissions
            if ("SHOP".equals(role) || "ADMIN".equals(role)) {
                model.addAttribute("userRole", role);
                model.addAttribute("username", username);

                Product product = productService.getProductById(id).orElse(null);
                if (product == null) {
                    return "redirect:/order-service/list_product?token=" + token + "&error=Produit non trouvé";
                }

                // Vérifier que le SHOP ne peut éditer que ses propres produits
                if ("SHOP".equals(role) && !product.getAddedBy().equals(username)) {
                    return "redirect:/order-service/list_product?token=" + token + "&error=Vous ne pouvez éditer que vos propres produits";
                }

                model.addAttribute("productform", product);
                model.addAttribute("categories", Category.values());
                return "new_product";
            }
        }
        return "redirect:/order-service/frontpage?error=Token invalide ou expiré";
    }

    @RequestMapping("/order-service/delete/{id}")
    public String deleteProduct(@PathVariable("id") Long id,
                                @RequestParam("token") String token) {

        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            String username = jwtUtil.extractUsername(token);

            // Vérifier les permissions
            if ("SHOP".equals(role) || "ADMIN".equals(role)) {
                // Pour SHOP, vérifier que c'est leur produit
                if ("SHOP".equals(role)) {
                    Product product = productService.getProductById(id).orElse(null);
                    if (product != null && !product.getAddedBy().equals(username)) {
                        return "redirect:/order-service/list_product?token=" + token + "&error=Vous ne pouvez supprimer que vos propres produits";
                    }
                }

                productService.deleteProduct(id);
                return "redirect:/order-service/list_product?token=" + token;
            }
        }
        return "redirect:/order-service/frontpage?error=Token invalide ou expiré";
    }

    @RequestMapping(value = "/order-service/save", method = RequestMethod.POST)
    public String saveProduct(@ModelAttribute("productform") Product product,
                              @RequestParam("token") String token) {

        String username = null;
        String role = null;

        if (token != null && jwtUtil.validateToken(token)) {
            username = jwtUtil.extractUsername(token);
            role = jwtUtil.extractRole(token);
        } else {
            return "redirect:/order-service/frontpage?error=Token invalide ou expiré";
        }

        // Vérifier les permissions
        if (!"SHOP".equals(role) && !"ADMIN".equals(role)) {
            return "redirect:/order-service/frontpage?error=Accès non autorisé";
        }

        if (product.getId() != null) {
            // Update: preserve existing fields not in form
            Product existing = productService.getProductById(product.getId()).orElse(null);
            if (existing != null) {
                // Vérifier que SHOP ne peut modifier que ses propres produits
                if ("SHOP".equals(role) && !existing.getAddedBy().equals(username)) {
                    return "redirect:/order-service/list_product?token=" + token + "&error=Vous ne pouvez modifier que vos propres produits";
                }

                product.setCreatedAt(existing.getCreatedAt());
                product.setAddedBy(existing.getAddedBy());
                if (product.getStatus() == null) product.setStatus(existing.getStatus());
            }
        } else {
            // Create: set initial fields
            product.setCreatedAt(new Date(System.currentTimeMillis()));
            if (product.getStatus() == null) {
                product.setStatus(ProductStatus.AVAILABLE);
            }
            if (username != null) {
                product.setAddedBy(username);
            }
        }

        productService.createProduct(product);
        return "redirect:"+ gatewayUrl +"/order-service/list_product?token=" + token;
    }

    @RequestMapping("/order-service/list_product")
    public String listProducts(@RequestParam("token") String token,
                               Model model) {
        model.addAttribute("gatewayUrl", gatewayUrl);
        model.addAttribute("token", token);
        List<Product> listProducts;

        if (token != null && jwtUtil.validateToken(token)) {
            String role = jwtUtil.extractRole(token);
            String username = jwtUtil.extractUsername(token);

            model.addAttribute("userRole", role);
            model.addAttribute("username", username);

            if ("SHOP".equals(role)) {
                // Shop owners only see their own products
                listProducts = productService.getProductsByAddedBy(username);
            } else if ("ADMIN".equals(role)) {
                // Admin sees all products
                listProducts = productService.getAllProducts();
            } else {
                // CLIENT or others - peut-être rediriger vers frontpage
                return "redirect:/order-service/frontpage?token=" + token + "&error=Accès non autorisé à la liste des produits";
            }
        } else {
            // Not logged in or invalid token
            return "redirect:/order-service/frontpage?error=Token invalide ou expiré";
        }

        model.addAttribute("listProducts", listProducts);
        return "list_product";
    }

    @GetMapping("/order-service/api/products/{id}")
    @ResponseBody
    public ResponseEntity<ProductDTO> getEnrichedProduct(@PathVariable("id") Long id) {
        return productService.getEnrichedProductById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/order-service/api/products/{id}/with-traceability")
    @ResponseBody
    public ResponseEntity<?> getProductWithTraceability(@PathVariable("id") Long id) {
        return productService.getProductWithTraceability(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/order-service/products/add")
    @ResponseBody
    public ResponseEntity<?> createProductWithBlockchain(@RequestBody ProductRequest productRequest) {
        try {
            Product product = productService.createProductWithBlockchainValidation(productRequest);
            return ResponseEntity.status(HttpStatus.CREATED).body(
                new ProductCreationResponse(true, "Product created successfully", product.getId(), null)
            );
        } catch (BlockchainValidationException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ProductCreationResponse(false, ex.getMessage(), null, ex.getMessage())
            );
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ProductCreationResponse(false, "Internal server error", null, ex.getMessage())
            );
        }
    }

    public static class ProductCreationResponse {
        public boolean success;
        public String message;
        public Long productId;
        public String error;

        public ProductCreationResponse(boolean success, String message, Long productId, String error) {
            this.success = success;
            this.message = message;
            this.productId = productId;
            this.error = error;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Long getProductId() { return productId; }
        public String getError() { return error; }
    }
}