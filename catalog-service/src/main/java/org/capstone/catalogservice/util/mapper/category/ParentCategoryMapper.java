package org.capstone.catalogservice.util.mapper.category;


import lombok.RequiredArgsConstructor;
import org.capstone.catalogservice.domain.Category;
import org.capstone.catalogservice.service.CategoryService;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ParentCategoryMapper {
    private final CategoryService categoryService;

    @Named("mapCategoryId")
    public Category mapParentCategoryById(Long parentCategoryId){
        if (parentCategoryId == null) {
            return null;
        }
        return categoryService.getCategory(parentCategoryId);
    }

}
