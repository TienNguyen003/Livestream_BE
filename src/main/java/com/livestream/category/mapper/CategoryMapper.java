package com.livestream.category.mapper;

import com.livestream.category.dto.request.CategoryRequest;
import com.livestream.category.dto.response.CategoryResponse;
import com.livestream.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    Category toCategory(CategoryRequest request);

    CategoryResponse toCategoryResponse(Category category);

    void updateCategory(@MappingTarget Category category, CategoryRequest request);
}
