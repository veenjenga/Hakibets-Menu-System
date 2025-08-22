package com.hakibets.menu_dashboard.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.LocalDateTime; // Changed from LocalDate to LocalDateTime

@Entity
@Table(name = "category_menu")
@Data
public class CategoryMenu {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "priority", nullable = true) // Matches table's YES null
    private Integer priority;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "created_at", nullable = true) // Matches table's YES null with default
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = true) // Matches table's YES null with default
    private LocalDateTime updatedAt;

    // Optional: Constructor to set defaults
    public CategoryMenu() {
        this.createdAt = LocalDateTime.now(); // Override if needed, or let DB handle
        this.updatedAt = LocalDateTime.now(); // Override if needed, or let DB handle
    }
}