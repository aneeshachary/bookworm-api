package com.bookworm.api.controller;

import com.bookworm.api.dto.CategoryDto;
import com.bookworm.api.entity.Category;
import com.bookworm.api.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class CatalogueController {

    private final CategoryRepository categoryRepository;

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDto>> listCategories() {
        List<CategoryDto> categories = categoryRepository.findAll().stream()
                .map(c -> new CategoryDto(c.getSlug(), c.getLabel()))
                .toList();
        return ResponseEntity.ok(categories);
    }
}
