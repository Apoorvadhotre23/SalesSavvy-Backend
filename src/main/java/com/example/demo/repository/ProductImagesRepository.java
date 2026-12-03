package com.example.demo.repository;

import java.util.List;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.ProductImages;

@Repository
public interface ProductImagesRepository extends JpaRepository<ProductImages, Integer>{

	 List<ProductImages> findByProduct_ProductId(int productId);
	 List<ProductImages> findByProduct_ProductIdIn(Collection<Integer> productIds);
}
