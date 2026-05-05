package com.webtruyen.bespring.service.translatorgroups;

import com.webtruyen.bespring.common.exception.BadRequestException;
import com.webtruyen.bespring.common.exception.NotFoundException;
import com.webtruyen.bespring.common.response.PageMeta;
import com.webtruyen.bespring.common.response.PageResult;
import com.webtruyen.bespring.common.util.QueryHelper;
import com.webtruyen.bespring.security.CurrentUser;
import com.webtruyen.bespring.shared.model.TranslatorGroup;
import com.webtruyen.bespring.repository.TranslatorGroupRepository;
import com.webtruyen.bespring.dto.translatorgroups.CreateTranslatorGroupRequest;
import com.webtruyen.bespring.dto.translatorgroups.UpdateTranslatorGroupRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class TranslatorGroupsService {

    private final TranslatorGroupRepository translatorGroupRepository;
    private final MongoTemplate mongoTemplate;

    public TranslatorGroupsService(TranslatorGroupRepository translatorGroupRepository, MongoTemplate mongoTemplate) {
        this.translatorGroupRepository = translatorGroupRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public TranslatorGroup create(CreateTranslatorGroupRequest request, CurrentUser currentUser) {
        if (translatorGroupRepository.existsByGroupName(request.getGroupName())) {
            throw new BadRequestException("Translator group name already exists. Please choose another name.");
        }

        TranslatorGroup group = TranslatorGroup.builder()
            .groupName(request.getGroupName())
            .groupDescription(request.getGroupDescription())
            .groupImgUrl(request.getGroupImgUrl())
            .groupStatus("inactive")
            .owner(currentUser.id())
            .users(List.of(currentUser.id()))
            .books(List.of())
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .build();

        return translatorGroupRepository.save(group);
    }

    public PageResult<TranslatorGroup> findAll(Map<String, String> queryParams) {
        int current = QueryHelper.current(queryParams, 1);
        int pageSize = QueryHelper.pageSize(queryParams, 10);

        Query query = new Query();
        queryParams.forEach((k, v) -> {
            if (v == null || v.isBlank()) return;
            if ("current".equals(k) || "pageSize".equals(k) || "sort".equals(k)) return;
            query.addCriteria(Criteria.where(k).is(v));
        });

        long total = mongoTemplate.count(query, TranslatorGroup.class);
        int pages = (int) Math.ceil(total / (double) pageSize);

        query.with(QueryHelper.parseSort(queryParams, Sort.by(Sort.Direction.DESC, "createdAt")))
            .skip((long) (current - 1) * pageSize)
            .limit(pageSize);

        List<TranslatorGroup> result = mongoTemplate.find(query, TranslatorGroup.class);
        return new PageResult<>(new PageMeta(current, pageSize, pages, total), result);
    }

    public PageResult<TranslatorGroup> findByUser(Map<String, String> queryParams, String userId) {
        int current = QueryHelper.current(queryParams, 1);
        int pageSize = QueryHelper.pageSize(queryParams, 10);

        List<TranslatorGroup> groups = translatorGroupRepository.findByUsersContaining(userId);

        int total = groups.size();
        int pages = (int) Math.ceil(total / (double) pageSize);
        int fromIndex = Math.max(0, (current - 1) * pageSize);
        int toIndex = Math.min(total, fromIndex + pageSize);

        List<TranslatorGroup> result = fromIndex >= toIndex ? List.of() : groups.subList(fromIndex, toIndex);
        return new PageResult<>(new PageMeta(current, pageSize, pages, total), result);
    }

    public TranslatorGroup findByGroupId(String groupId) {
        return translatorGroupRepository.findById(groupId)
            .orElseThrow(() -> new NotFoundException("Translator group not found"));
    }

    public Map<String, Object> update(UpdateTranslatorGroupRequest request) {
        TranslatorGroup group = findByGroupId(request.getId());
        if (request.getGroupName() != null) group.setGroupName(request.getGroupName());
        if (request.getGroupDescription() != null) group.setGroupDescription(request.getGroupDescription());
        if (request.getGroupImgUrl() != null) group.setGroupImgUrl(request.getGroupImgUrl());
        if (request.getGroupStatus() != null) group.setGroupStatus(request.getGroupStatus());
        if (request.getUsers() != null) group.setUsers(request.getUsers());
        if (request.getBooks() != null) group.setBooks(request.getBooks());
        group.setUpdatedAt(Instant.now());
        translatorGroupRepository.save(group);
        return Map.of("modified", true, "_id", group.getId());
    }

    public Map<String, Object> remove(String id) {
        TranslatorGroup group = findByGroupId(id);
        translatorGroupRepository.delete(group);
        return Map.of("deleted", true, "_id", id);
    }

    public void addBookToGroup(String groupId, String bookId) {
        TranslatorGroup group = findByGroupId(groupId);
        if (!group.getBooks().contains(bookId)) {
            group.getBooks().add(bookId);
            group.setUpdatedAt(Instant.now());
            translatorGroupRepository.save(group);
        }
    }
}
