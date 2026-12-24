package com.campus.lostfound.dto;

import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 新增/编辑表单绑定对象。
 *
 * <p>校验提示中的 {validation.xxx} 是 MessageSource 的 key，
 * 会根据当前 Locale 自动解析成中文或英文，实现"校验提示随语言切换"。
 * 而字段值本身（如物品名称、地点）永远按用户原始输入保存，不受语言影响。
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemForm {

    private Long id;

    @NotBlank(message = "{validation.itemName.notblank}")
    @Size(max = 80, message = "{validation.itemName.size}")
    private String itemName;

    @NotNull(message = "{validation.category.notnull}")
    private ItemCategory category;

    @NotBlank(message = "{validation.location.notblank}")
    @Size(max = 120, message = "{validation.location.size}")
    private String location;

    /** 以下三项为选填的精确定位信息，用于补充物品的具体位置 */
    @Size(max = 60, message = "{validation.floor.size}")
    private String floor;

    @Size(max = 20, message = "{validation.rowNo.size}")
    private String rowNo;

    @Size(max = 20, message = "{validation.seatNo.size}")
    private String seatNo;

    @NotNull(message = "{validation.foundDate.notnull}")
    @PastOrPresent(message = "{validation.foundDate.past}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate foundDate;

    @NotBlank(message = "{validation.contact.notblank}")
    @Size(max = 100, message = "{validation.contact.size}")
    private String contact;

    @NotNull(message = "{validation.status.notnull}")
    private ItemStatus status;

    @Size(max = 500, message = "{validation.description.size}")
    private String description;
}
