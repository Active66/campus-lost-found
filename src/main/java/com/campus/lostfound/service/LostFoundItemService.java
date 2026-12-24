package com.campus.lostfound.service;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.LostFoundItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 业务逻辑层接口：Controller 不直接依赖 Repository。
 */
public interface LostFoundItemService {

    /** 按关键字 / 类别 / 状态组合检索，并分页返回 */
    Page<LostFoundItem> search(String keyword, ItemCategory category, ItemStatus status, Pageable pageable);

    Optional<LostFoundItem> findById(Long id);

    LostFoundItem create(ItemForm form, AppUser owner);

    LostFoundItem update(Long id, ItemForm form);

    void delete(Long id);

    /** 编辑回显：实体 → 表单对象 */
    ItemForm toForm(LostFoundItem item);

    long count();

    /** 按状态聚合计数：返回各状态 → 数量，供列表页概览卡一次查询完成 */
    Map<ItemStatus, Long> countByStatus();

    /** 一次性返回全部条目（不分页） */
    List<LostFoundItem> findAll();
}
