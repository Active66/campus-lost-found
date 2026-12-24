package com.campus.lostfound.service.impl;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.repository.LostFoundItemRepository;
import com.campus.lostfound.service.LostFoundItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 业务实现：使用 JPA Specification 拼接动态查询条件 + Pageable 分页。
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LostFoundItemServiceImpl implements LostFoundItemService {

    private final LostFoundItemRepository repository;

    @Override
    public Page<LostFoundItem> search(String keyword, ItemCategory category, ItemStatus status, Pageable pageable) {
        Specification<LostFoundItem> spec = (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            // 关键字：物品名称 / 描述模糊匹配（大小写不敏感）
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("itemName")), like),
                        cb.like(cb.lower(root.get("description")), like)
                ));
            }
            // 类别精确筛选
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            // 状态精确筛选
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
        return repository.findAll(spec, pageable);
    }

    @Override
    public Optional<LostFoundItem> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public LostFoundItem create(ItemForm form, AppUser owner) {
        LostFoundItem item = LostFoundItem.builder().postedBy(owner).build();
        applyForm(item, form);
        return repository.save(item);
    }

    @Override
    @Transactional
    public LostFoundItem update(Long id, ItemForm form) {
        LostFoundItem item = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found: " + id));
        applyForm(item, form);
        return repository.save(item);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public ItemForm toForm(LostFoundItem item) {
        return ItemForm.builder()
                .id(item.getId())
                .itemName(item.getItemName())
                .category(item.getCategory())
                .location(item.getLocation())
                .floor(item.getFloor())
                .rowNo(item.getRowNo())
                .seatNo(item.getSeatNo())
                .foundDate(item.getFoundDate())
                .contact(item.getContact())
                .status(item.getStatus())
                .description(item.getDescription())
                .build();
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    public Map<ItemStatus, Long> countByStatus() {
        Map<ItemStatus, Long> counts = new EnumMap<>(ItemStatus.class);
        for (Object[] row : repository.countGroupedByStatus()) {
            counts.put((ItemStatus) row[0], (Long) row[1]);
        }
        // 补齐没有数据的枚举值，避免模板读取到 null
        for (ItemStatus status : ItemStatus.values()) {
            counts.putIfAbsent(status, 0L);
        }
        return counts;
    }

    @Override
    public List<LostFoundItem> findAll() {
        return repository.findAll();
    }

    /** 表单 → 实体（新增和编辑共用，避免重复代码） */
    private void applyForm(LostFoundItem item, ItemForm form) {
        item.setItemName(form.getItemName().trim());
        item.setCategory(form.getCategory());
        item.setLocation(form.getLocation().trim());
        item.setFloor(trimToNull(form.getFloor()));
        item.setRowNo(trimToNull(form.getRowNo()));
        item.setSeatNo(trimToNull(form.getSeatNo()));
        item.setFoundDate(form.getFoundDate());
        item.setContact(form.getContact().trim());
        item.setStatus(form.getStatus());
        item.setDescription(form.getDescription());
    }

    /** 空字符串统一存为 null，避免空文本被当成有效座位号 */
    private String trimToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
