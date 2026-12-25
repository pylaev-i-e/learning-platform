package ru.learningplatform.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.learningplatform.dto.CategoryDto.CategoryRequest;
import ru.learningplatform.dto.CategoryDto.CategoryResponse;
import ru.learningplatform.entity.Category;
import ru.learningplatform.repository.CategoryRepository;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categories;

    public CategoryService(CategoryRepository categories) {
        this.categories = categories;
    }

    public List<CategoryResponse> all() {
        return categories.findAll().stream().map(CategoryResponse::from).toList();
    }

    public CategoryResponse get(Long id) {
        return CategoryResponse.from(findCategory(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest input) {
        String name = input.name().strip();
        checkName(name);
        return CategoryResponse.from(categories.save(new Category(name)));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest input) {
        Category category = findCategory(id);
        String name = input.name().strip();
        if (!name.equals(category.getName())) {
            checkName(name);
            category.update(name);
        }
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(Long id) {
        categories.delete(findCategory(id));
    }

    private void checkName(String name) {
        if (categories.existsByName(name)) {
            throw ApiException.conflict("Категория с таким названием уже существует");
        }
    }

    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> ApiException.notFound("Категория не найдена"));
    }
}
