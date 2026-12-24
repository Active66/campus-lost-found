package com.campus.lostfound.repository;

import com.campus.lostfound.entity.LostFoundItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 数据访问层：继承 JpaRepository 获得基础 CRUD，
 * 继承 JpaSpecificationExecutor 支持动态条件 + Pageable 分页检索。
 */
@Repository
public interface LostFoundItemRepository
        extends JpaRepository<LostFoundItem, Long>, JpaSpecificationExecutor<LostFoundItem> {

    /** 详情/编辑需要展示发布者，避免 open-in-view=false 时的懒加载异常 */
    @Override
    @EntityGraph(attributePaths = "postedBy")
    Optional<LostFoundItem> findById(Long id);

    /** 按状态聚合计数：一次 JPQL GROUP BY 查询取回各状态数量，替代列表页多次 count 往返 */
    @Query("select i.status, count(i) from LostFoundItem i group by i.status")
    List<Object[]> countGroupedByStatus();
}
