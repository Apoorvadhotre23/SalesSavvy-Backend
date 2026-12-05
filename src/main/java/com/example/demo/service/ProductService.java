package com.example.demo.service;

import java.util.ArrayList;



import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ProductCreateDTO;
import com.example.demo.entity.Categories;
import com.example.demo.entity.ProductImages;
import com.example.demo.entity.Products;
import com.example.demo.repository.CategoriesRepository;
import com.example.demo.repository.ProductImagesRepository;
import com.example.demo.repository.ProductsRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import java.util.HashMap;
import java.util.Map;

@Service
public class ProductService {
	
	ProductsRepository productsRepository;
	ProductImagesRepository productImagesRepository;
	CategoriesRepository categoriesRepository;
	
	public ProductService(ProductsRepository productsRepository, ProductImagesRepository productImagesRepository, CategoriesRepository categoriesRepository) {
			this.productsRepository =  productsRepository;
			this.productImagesRepository = productImagesRepository;
			this.categoriesRepository = categoriesRepository;
	}
	
	public List<Products> getProductsCategory(String categoryName) {
	  if(categoryName != null && !categoryName.isEmpty()) {
		Optional<Categories> optionalCategory = categoriesRepository.findByCategoryName(categoryName);
			if(optionalCategory.isPresent()) {
				Categories category = optionalCategory.get();
				return productsRepository.findByCategory_CategoryId(category.getCategoryId());
			}else {
				throw new RuntimeException("Category Not found");
			}
		
		} else {
			return productsRepository.findAll();
		}
		
		
	}
	
	public List<String> getProductImage(Integer productId) {
		List<ProductImages> productImgaes =  productImagesRepository.findByProduct_ProductId(productId);
		List<String> imageUrls = new ArrayList<>();
		
		for (ProductImages image : productImgaes) {
			imageUrls.add(image.getImageUrl());
		}
		return imageUrls;
	}

	// Products Images
	
	
	public Optional<Products> getProductById(Integer productId) {
	    return productsRepository.findById(productId);
	}
	
	

	public List<Products> searchProducts(String keyword) {

		if (keyword == null || keyword.trim().isEmpty()) {
			return new ArrayList<>();
		}

		String searchText = keyword.trim().toLowerCase();

		// Handle common singular/plural category searches
		if (searchText.equals("shirts")) {
			searchText = "shirt";
		} else if (searchText.equals("mobiles")) {
			searchText = "mobile";
		} else if (searchText.equals("pants")) {
			searchText = "pant";
		} else if (searchText.equals("accessory")
		        || searchText.equals("accessories")
		        || searchText.equals("accesories")) {
		    searchText = "accesories";
		}

		return productsRepository.searchProducts(searchText);
	}
	
	// Product adding 
	public Products createProduct(ProductCreateDTO dto) {

	    if (dto.name() == null || dto.name().trim().isEmpty()) {
	        throw new IllegalArgumentException("Product name is required");
	    }

	    if (dto.price() == null || dto.price().signum() <= 0) {
	        throw new IllegalArgumentException("Price must be greater than zero");
	    }

	    if (dto.stock() < 0) {
	        throw new IllegalArgumentException("Stock cannot be negative");
	    }

	    if (dto.categoryId() == null) {
	        throw new IllegalArgumentException("Category is required");
	    }

	    Categories category = categoriesRepository.findById(dto.categoryId())
	            .orElseThrow(() -> new IllegalArgumentException("Category not found"));

	    Products product = new Products(
	            dto.name().trim(),
	            dto.description(),
	            dto.price(),
	            dto.stock(),
	            category
	    );

	    // Save the product first so it has a product ID
	    Products savedProduct = productsRepository.save(product);

	    // Save each image URL as a separate row
	    if (dto.imageUrls() != null) {
	        for (String imageUrl : dto.imageUrls()) {
	            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
	                ProductImages productImage =
	                        new ProductImages(savedProduct, imageUrl.trim());

	                productImagesRepository.save(productImage);
	            }
	        }
	    }

	    return savedProduct;
	}
	
	// Product Update
	
	public Products updateProduct(Integer productId, ProductCreateDTO dto) {

	    Products product = productsRepository.findById(productId)
	            .orElseThrow(() -> new IllegalArgumentException("Product not found"));

	    if (dto.name() == null || dto.name().trim().isEmpty()) {
	        throw new IllegalArgumentException("Product name is required");
	    }

	    if (dto.price() == null || dto.price().signum() <= 0) {
	        throw new IllegalArgumentException("Price must be greater than zero");
	    }

	    if (dto.stock() < 0) {
	        throw new IllegalArgumentException("Stock cannot be negative");
	    }

	    if (dto.categoryId() == null) {
	        throw new IllegalArgumentException("Category is required");
	    }

	    Categories category = categoriesRepository.findById(dto.categoryId())
	            .orElseThrow(() -> new IllegalArgumentException("Category not found"));

	    product.setName(dto.name().trim());
	    product.setDescription(dto.description());
	    product.setPrice(dto.price());
	    product.setStock(dto.stock());
	    product.setCategory(category);

	    Products updatedProduct = productsRepository.save(product);

	    // Replace images only when imageUrls was included in the request
	    if (dto.imageUrls() != null) {
	        List<ProductImages> existingImages =
	                productImagesRepository.findByProduct_ProductId(productId);

	        productImagesRepository.deleteAll(existingImages);

	        for (String imageUrl : dto.imageUrls()) {
	            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
	                productImagesRepository.save(
	                        new ProductImages(updatedProduct, imageUrl.trim())
	                );
	            }
	        }
	    }

	    return updatedProduct;
	}

	
	@Transactional
	public void deleteProduct(Integer productId) {

	    Products product = productsRepository.findById(productId)
	            .orElseThrow(() -> new IllegalArgumentException("Product not found"));

	    List<ProductImages> images =
	            productImagesRepository.findByProduct_ProductId(productId);

	    productImagesRepository.deleteAll(images);

	    productsRepository.delete(product);
	}
	
	
	// Paginantion
	
	public Page<Products> getProductsPage(int page, int size) {

	    Pageable pageable = PageRequest.of(page, size);

	    return productsRepository.findAll(pageable);
	}
	
	
	public Map<Integer, List<String>> getProductImagesForProducts(
	        List<Products> products) {

	    // Store all product IDs
	    List<Integer> productIds = new ArrayList<>();

	    for (Products product : products) {
	        productIds.add(product.getProductId());
	    }

	    // Fetch images for all products in one query
	    List<ProductImages> images =
	            productImagesRepository.findByProduct_ProductIdIn(productIds);

	    // Store images product-wise
	    Map<Integer, List<String>> imagesMap = new HashMap<>();

	    for (ProductImages image : images) {

	        Integer productId = image.getProduct().getProductId();

	        if (!imagesMap.containsKey(productId)) {
	            imagesMap.put(productId, new ArrayList<>());
	        }

	        imagesMap.get(productId).add(image.getImageUrl());
	    }

	    return imagesMap;
	}
}
