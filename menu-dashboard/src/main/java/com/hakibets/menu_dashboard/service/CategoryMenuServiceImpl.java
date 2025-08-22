package com.hakibets.menu_dashboard.service;

import com.hakibets.menu_dashboard.dto.CategoryMenuDTO;
import com.hakibets.menu_dashboard.entity.CategoryMenu;
import com.hakibets.menu_dashboard.exception.ResourceNotFoundException;
import com.hakibets.menu_dashboard.repository.CategoryMenuRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryMenuServiceImpl implements CategoryMenuService {
    private final CategoryMenuRepository repository;

    public CategoryMenuServiceImpl(CategoryMenuRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<CategoryMenuDTO> getAll() {
        return repository.findAll(Sort.by("priority").ascending()).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public CategoryMenuDTO getById(Long id) {
        return repository.findById(id).map(this::toDTO).orElseThrow(() -> new ResourceNotFoundException("CategoryMenu not found with id " + id));
    }

    @Override
    public CategoryMenuDTO create(CategoryMenuDTO dto) {
        CategoryMenu entity = toEntity(dto);
        entity.setCreatedAt(LocalDate.now().atStartOfDay()); // Convert LocalDate to LocalDateTime
        entity.setUpdatedAt(LocalDateTime.now()); // Use LocalDateTime directly
        return toDTO(repository.save(entity));
    }

    @Override
    public CategoryMenuDTO update(Long id, CategoryMenuDTO dto) {
        CategoryMenu entity = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("CategoryMenu not found with id " + id));
        BeanUtils.copyProperties(dto, entity, "id", "createdAt", "updatedAt"); // Updated field names
        entity.setUpdatedAt(LocalDateTime.now()); // Use LocalDateTime
        return toDTO(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        CategoryMenu entity = repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("CategoryMenu not found with id " + id));
        repository.delete(entity);
    }

    private CategoryMenuDTO toDTO(CategoryMenu entity) {
        CategoryMenuDTO dto = new CategoryMenuDTO();
        BeanUtils.copyProperties(entity, dto);
        // Convert LocalDateTime to String for DTO
        dto.setCreatedDate(entity.getCreatedAt() != null ? entity.getCreatedAt().toString() : null);
        dto.setUpdatedDate(entity.getUpdatedAt() != null ? entity.getUpdatedAt().toString() : null);
        return dto;
    }

    private CategoryMenu toEntity(CategoryMenuDTO dto) {
        CategoryMenu entity = new CategoryMenu();
        BeanUtils.copyProperties(dto, entity);
        // If DTO provides dates as strings, parse them (optional, adjust based on DTO)
        if (dto.getCreatedDate() != null) {
            entity.setCreatedAt(LocalDateTime.parse(dto.getCreatedDate())); // Adjust parsing if needed
        }
        if (dto.getUpdatedDate() != null) {
            entity.setUpdatedAt(LocalDateTime.parse(dto.getUpdatedDate())); // Adjust parsing if needed
        }
        return entity;
    }
}