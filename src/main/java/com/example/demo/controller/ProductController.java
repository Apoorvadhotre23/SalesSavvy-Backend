package com.example.demo.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ProductCreateDTO;
import com.example.demo.entity.Products;
import com.example.demo.entity.Role;
import com.example.demo.entity.Users;
import com.example.demo.service.ProductService;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/products")
public class ProductController {
	
	ProductService productService;
	
	public ProductController(ProductService productService) {
		this.productService =  productService;
	}



@GetMapping
public ResponseEntity<Map<String, Object>> getProducts(
        @RequestParam String category,
        HttpServletRequest request) {

    try {
        Users authenticatedUser =
                (Users) request.getAttribute("authenticatedUser");

        if (authenticatedUser == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("Error", "Unauthorized Access"));
        }

        // Fetch products
        List<Products> products =
                productService.getProductsCategory(category);

        Map<String, Object> response = new HashMap<>();

        // User information
        Map<String, String> userInfo = new HashMap<>();
        userInfo.put("name", authenticatedUser.getUsername());
        userInfo.put("role", authenticatedUser.getRole().name());

        response.put("user", userInfo);

        // Product information
        List<Map<String, Object>> productList = new ArrayList<>();

        for (Products product : products) {

            Map<String, Object> productDetails = new HashMap<>();

            productDetails.put("productId", product.getProductId());
            productDetails.put("name", product.getName());
            productDetails.put("price", product.getPrice());
            productDetails.put("description", product.getDescription());
            productDetails.put("stock", product.getStock());

            // Fetch images for each product
            List<String> images =
                    productService.getProductImage(product.getProductId());

            productDetails.put("image", images);

            productList.add(productDetails);
        }

        response.put("products", productList);

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        return ResponseEntity.badRequest()
                .body(Map.of("Error", e.getMessage()));
    }
}

	
	
	
	
	
	// Products Details Controller
	
	

     @GetMapping("/{productId}")
     public ResponseEntity<Map<String, Object>> getProductById(
    		 @PathVariable Integer productId,
    		 HttpServletRequest request) {

    	 Users authenticatedUser = (Users) request.getAttribute("authenticatedUser");

    	 if (authenticatedUser == null) {
    		 return ResponseEntity.status(401).body(Map.of("error", "Unauthorized Access"));
    	 }

    	 Optional<Products> optionalProduct = productService.getProductById(productId);

    	 if (optionalProduct.isEmpty()) {
    		 return ResponseEntity.status(404).body(Map.of("error", "Product not found"));
    	 }

    	 Products product = optionalProduct.get();

    	 Map<String, Object> productDetails = new HashMap<>();

    	 productDetails.put("productId", product.getProductId());
    	 productDetails.put("name", product.getName());
    	 productDetails.put("description", product.getDescription());
    	 productDetails.put("price", product.getPrice());
    	 productDetails.put("stock", product.getStock());

    	 List<String> images = productService.getProductImage(product.getProductId());

         productDetails.put("image", images);

         return ResponseEntity.ok(productDetails);
     }
     
     

@GetMapping("/search")
public ResponseEntity<?> searchProducts(
        @RequestParam String keyword,
        HttpServletRequest request) {

    // Step 1: Check authenticated user
    Users authenticatedUser =
            (Users) request.getAttribute("authenticatedUser");

    if (authenticatedUser == null) {
        return ResponseEntity.status(401)
                .body(Map.of("error", "Please login first"));
    }

    // Step 2: Search products using keyword
    List<Products> products = productService.searchProducts(keyword);

    // Step 3: Prepare product response
    List<Map<String, Object>> productList = new ArrayList<>();

    for (Products product : products) {

        Map<String, Object> productDetails = new HashMap<>();

        productDetails.put("productId", product.getProductId());
        productDetails.put("name", product.getName());
        productDetails.put("description", product.getDescription());
        productDetails.put("price", product.getPrice());
        productDetails.put("stock", product.getStock());

        // Fetch product images
        List<String> images =
                productService.getProductImage(product.getProductId());

        productDetails.put("image", images);

        productList.add(productDetails);
    }

    // Step 4: Return matching products
    return ResponseEntity.ok(Map.of("products", productList));
}



// Product creation 
@PostMapping
public ResponseEntity<?> createProduct(
        @RequestBody ProductCreateDTO dto,
        HttpServletRequest request) {

    Users authenticatedUser =
            (Users) request.getAttribute("authenticatedUser");

    if (authenticatedUser == null) {
        return ResponseEntity.status(401)
                .body(Map.of("error", "Please login first"));
    }

    if (authenticatedUser.getRole() != Role.ADMIN) {
        return ResponseEntity.status(403)
                .body(Map.of("error", "Only admins can add products"));
    }

    try {
        Products savedProduct = productService.createProduct(dto);

        return ResponseEntity.status(201).body(Map.of(
                "message", "Product created successfully",
                "productId", savedProduct.getProductId(),
                "name", savedProduct.getName()
        ));

    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
    }
}

// Product updation 
@PutMapping("/{productId}")
public ResponseEntity<?> updateProduct(
        @PathVariable Integer productId,
        @RequestBody ProductCreateDTO dto,
        HttpServletRequest request) {

    Users authenticatedUser =
            (Users) request.getAttribute("authenticatedUser");

    if (authenticatedUser == null) {
        return ResponseEntity.status(401)
                .body(Map.of("error", "Please login first"));
    }

    if (authenticatedUser.getRole() != Role.ADMIN) {
        return ResponseEntity.status(403)
                .body(Map.of("error", "Only admins can update products"));
    }

    try {
        Products updatedProduct =
                productService.updateProduct(productId, dto);

        return ResponseEntity.ok(Map.of(
                "message", "Product updated successfully",
                "productId", updatedProduct.getProductId(),
                "name", updatedProduct.getName()
        ));

    } catch (IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
    }
}




// delete operation

@DeleteMapping("/{productId}")
public ResponseEntity<?> deleteProduct(
        @PathVariable Integer productId,
        HttpServletRequest request) {

    Users authenticatedUser =
            (Users) request.getAttribute("authenticatedUser");

    if (authenticatedUser == null) {
        return ResponseEntity.status(401)
                .body(Map.of("error", "Please login first"));
    }

    if (authenticatedUser.getRole() != Role.ADMIN) {
        return ResponseEntity.status(403)
                .body(Map.of("error", "Only admins can delete products"));
    }

    try {
        productService.deleteProduct(productId);

        return ResponseEntity.ok(Map.of(
                "message", "Product deleted successfully",
                "productId", productId
        ));

    } catch (IllegalArgumentException e) {
        return ResponseEntity.status(404)
                .body(Map.of("error", e.getMessage()));
    }
}


// Paginantion method 

@GetMapping("/paged")
public ResponseEntity<Map<String, Object>> getProductsWithPagination(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        HttpServletRequest request) {

    try {
        Users authenticatedUser =
                (Users) request.getAttribute("authenticatedUser");

        if (authenticatedUser == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("Error", "Unauthorized Access"));
        }

        if (authenticatedUser.getRole() != Role.ADMIN) {
            return ResponseEntity.status(403)
                    .body(Map.of("Error", "Access Denied"));
        }

        Page<Products> productPage =
                productService.getProductsPage(page, size);

        List<Map<String, Object>> productList = new ArrayList<>();
        Map<Integer, List<String>> imagesMap =
                productService.getProductImagesForProducts(
                        productPage.getContent()
                );

        for (Products product : productPage.getContent()) {

            Map<String, Object> productDetails = new HashMap<>();

            productDetails.put("productId", product.getProductId());
            productDetails.put("name", product.getName());
            productDetails.put("price", product.getPrice());
            productDetails.put("description", product.getDescription());
            productDetails.put("stock", product.getStock());

            List<String> images =
                    imagesMap.getOrDefault(
                            product.getProductId(),
                            new ArrayList<>()
                    );

            productDetails.put("image", images);

            productList.add(productDetails);
        }

        Map<String, Object> response = new HashMap<>();

        response.put("products", productList);
        response.put("currentPage", productPage.getNumber());
        response.put("totalPages", productPage.getTotalPages());
        response.put("totalItems", productPage.getTotalElements());
        response.put("pageSize", productPage.getSize());
        response.put("lastPage", productPage.isLast());

        return ResponseEntity.ok(response);

    } catch (Exception e) {
        return ResponseEntity.badRequest()
                .body(Map.of("Error", e.getMessage()));
    }
}


}


