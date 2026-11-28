package com.example.demo.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductCreateDTO(
		String name,
        String description,
        BigDecimal price,
        int stock,
        Integer categoryId,
        List<String> imageUrls
		) {

}
