package com.uniblog.common.mapper;

import com.uniblog.post.Category;
import com.uniblog.post.dto.CategoryResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toCategoryResponse(Category category);
}
