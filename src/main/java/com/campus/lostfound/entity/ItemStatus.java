package com.campus.lostfound.entity;

/**
 * 信息状态：丢失 / 拾获 / 已认领。
 * 同样以枚举名称入库，语言只影响展示文案。
 */
public enum ItemStatus {
    LOST,     // 失物（待认领）
    FOUND,    // 招领（待认领）
    CLAIMED   // 已认领
}
