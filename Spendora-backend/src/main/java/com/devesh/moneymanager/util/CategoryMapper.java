package com.devesh.moneymanager.util;


import com.devesh.moneymanager.dto.CategoryDto;
import com.devesh.moneymanager.entity.CategoryEntity;
import org.mapstruct.Mapper;



@Mapper(componentModel = "spring")
public interface CategoryMapper {

   CategoryDto toDto(CategoryEntity category);
   CategoryEntity toEntity(CategoryDto categoryDto);
}
