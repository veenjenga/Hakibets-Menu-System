package com.hakibets.menu_dashboard.controller;

import com.hakibets.menu_dashboard.dto.CategoryMenuDTO;
import com.hakibets.menu_dashboard.service.CategoryMenuService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category_menu")
public class CategoryMenuController {
    private final CategoryMenuService service;

    public CategoryMenuController(CategoryMenuService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<CategoryMenuDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryMenuDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<CategoryMenuDTO> create(@RequestBody CategoryMenuDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryMenuDTO> update(@PathVariable Long id, @RequestBody CategoryMenuDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}