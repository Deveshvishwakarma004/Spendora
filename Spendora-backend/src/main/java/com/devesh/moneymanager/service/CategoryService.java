package com.devesh.moneymanager.service;

import com.devesh.moneymanager.dto.CategoryDto;
import com.devesh.moneymanager.entity.CategoryEntity;
import com.devesh.moneymanager.entity.ProfileEntity;
import com.devesh.moneymanager.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProfileService profileService;

    //Save Category
    public CategoryDto saveCategory(CategoryDto categoryDto) {
        ProfileEntity profile = profileService.getCurrentProfile();
        if(categoryRepository.existsByNameAndProfileId(categoryDto.getName(), profile.getId())){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category with name " + categoryDto.getName() + " already exists");
        }
        CategoryEntity newEntity = toEntity(categoryDto, profile);
        newEntity = categoryRepository.save(newEntity);
        return toDto(newEntity);
    }
    //get categories for current user
    public List<CategoryDto> getCategoriesForCurrentUser() {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> categories = categoryRepository.findByProfileId(profile.getId());
        return categories.stream().map(this::toDto).toList();
    }
    //get categories by type for current user
    public List<CategoryDto> getCategoriesForCurrentUserByType(String type) {
        ProfileEntity profile = profileService.getCurrentProfile();
        List<CategoryEntity> category = categoryRepository.findByTypeAndProfileId(type, profile.getId());
        return category.stream().map(this::toDto).toList();
    }

    public CategoryDto updateCategory(CategoryDto categoryDto, Long categoryId) {
        ProfileEntity profile = profileService.getCurrentProfile();
        CategoryEntity category = categoryRepository.findByIdAndProfileId(categoryId, profile.getId()).orElseThrow(()-> new RuntimeException("Category not found or not accessible"));
        category.setName(categoryDto.getName());
        category.setIcon(categoryDto.getIcon());
        categoryRepository.save(category);
        return toDto(category);
    }



    // Helper methods
    public CategoryDto toDto(CategoryEntity entity) {
        return CategoryDto.builder()
                .name(entity.getName())
                .type(entity.getType())
                .icon(entity.getIcon())
                .profile_id(entity.getProfile().getId())
                .build();
    }

    private CategoryEntity toEntity(CategoryDto categoryDto, ProfileEntity profile){
        return CategoryEntity.builder()
                .name(categoryDto.getName())
                .icon(categoryDto.getIcon())
                .type(categoryDto.getType())
                .profile(profile)
                .build();
    }
}
