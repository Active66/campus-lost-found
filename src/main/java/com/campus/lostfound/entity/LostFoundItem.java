package com.campus.lostfound.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 失物/招领信息实体。
 *
 * <p>设计要点：
 * <ul>
 *   <li>category / status 使用 {@link EnumType#STRING} 存储，前端始终提交枚举名，语言切换不改变数据；</li>
 *   <li>foundDate 使用 LocalDate，表单以 ISO 日期(yyyy-MM-dd)绑定，与语言无关；</li>
 *   <li>createdAt 由 JPA 生命周期回调自动填充，不暴露给表单。</li>
 * </ul>
 */
@Entity
@Table(name = "lost_found_items", indexes = {
        @Index(name = "idx_item_category", columnList = "category"),
        @Index(name = "idx_item_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LostFoundItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 物品名称 */
    @Column(nullable = false, length = 80)
    private String itemName;

    /** 类别 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ItemCategory category;

    /** 丢失/拾获地点（建筑级别，如"图书馆三楼自习区"） */
    @Column(nullable = false, length = 120)
    private String location;

    /** 楼层 / 区域（如"3F 自习区"，选填） */
    @Column(length = 60)
    private String floor;

    /** 排号（如"A"或"12"，选填） */
    @Column(length = 20)
    private String rowNo;

    /** 座位号 / 柜位号（如"07"，选填） */
    @Column(length = 20)
    private String seatNo;

    /** 丢失/拾获日期（表单统一使用 ISO 格式） */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate foundDate;

    /** 联系方式 */
    @Column(nullable = false, length = 100)
    private String contact;

    /** 状态 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemStatus status;

    /** 描述 */
    @Column(length = 500)
    private String description;

    /** 发布者（登录用户）；为空表示历史/管理员导入数据 */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "posted_by")
    private AppUser postedBy;

    /** 创建时间 */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
