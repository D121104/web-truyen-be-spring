package com.webtruyen.bespring.service.categories;

import com.webtruyen.bespring.dto.categories.CreateCategoryRequest;
import com.webtruyen.bespring.dto.categories.UpdateCategoryRequest;
import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.exception.NotFoundException;
import com.webtruyen.bespring.common.response.PageMeta;
import com.webtruyen.bespring.common.response.PageResult;
import com.webtruyen.bespring.common.util.QueryHelper;
import com.webtruyen.bespring.shared.model.Category;
import com.webtruyen.bespring.repository.CategoryRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class CategoriesService {

    private final CategoryRepository categoryRepository;
    private final MongoTemplate mongoTemplate;

    public CategoriesService(CategoryRepository categoryRepository, MongoTemplate mongoTemplate) {
        this.categoryRepository = categoryRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public Map<String, Object> create(CreateCategoryRequest request) {
        if (categoryRepository.existsByCategoryName(request.getCategoryName())) {
            throw new BadRequestException("Category already exist");
        }

        Category category = Category.builder()
            .categoryName(request.getCategoryName())
            .description(request.getDescription())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        Category saved = categoryRepository.save(category);
        return Map.of("_id", saved.getId());
    }

    public PageResult<Category> findAll(Map<String, String> queryParams) {
        int current = QueryHelper.current(queryParams, 1);
        int pageSize = QueryHelper.pageSize(queryParams, 10);

        Query query = new Query();
        queryParams.forEach((k, v) -> {
            if (v == null || v.isBlank()) return;
            if ("current".equals(k) || "pageSize".equals(k) || "sort".equals(k)) return;
            query.addCriteria(Criteria.where(k).is(v));
        });

        long total = mongoTemplate.count(query, Category.class);
        int pages = (int) Math.ceil(total / (double) pageSize);

        query.with(QueryHelper.parseSort(queryParams, Sort.by(Sort.Direction.DESC, "createdAt")))
            .skip((long) (current - 1) * pageSize)
            .limit(pageSize);

        List<Category> result = mongoTemplate.find(query, Category.class);
        return new PageResult<>(new PageMeta(current, pageSize, pages, total), result);
    }

    public Category findOne(String id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category not found"));
    }

    public Map<String, Object> update(UpdateCategoryRequest request) {
        Category category = findOne(request.getId());
        if (request.getCategoryName() != null) {
            category.setCategoryName(request.getCategoryName());
        }
        if (request.getDescription() != null) {
            category.setDescription(request.getDescription());
        }
        if (request.getBooks() != null) {
            category.setBooks(request.getBooks());
        }
        category.setUpdatedAt(Instant.now());
        categoryRepository.save(category);
        return Map.of("modified", true, "_id", category.getId());
    }

    public Map<String, Object> remove(String id) {
        Category category = findOne(id);
        categoryRepository.delete(category);
        return Map.of("deleted", true, "_id", id);
    }
}
