package com.hakibets.menu_dashboard.controller;

import com.hakibets.menu_dashboard.dto.MenuGameItemDTO;
import com.hakibets.menu_dashboard.service.MenuGameItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu_game_items")
public class MenuGameItemController {
    private final MenuGameItemService service;

    public MenuGameItemController(MenuGameItemService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<MenuGameItemDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuGameItemDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<MenuGameItemDTO> create(@RequestBody MenuGameItemDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuGameItemDTO> update(@PathVariable Long id, @RequestBody MenuGameItemDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}