package com.campus.lostfound.entity;

/**
 * 物品类别。数据库中以枚举名称（英文字符串）保存，
 * 页面显示时再根据当前 Locale 从资源文件取对应文案，因此切换语言不会污染表单数据。
 */
public enum ItemCategory {
    ELECTRONICS,   // 电子产品
    BOOKS,         // 书籍文具
    CLOTHING,      // 服饰
    KEYS,          // 钥匙
    CARD,          // 证件卡片
    DAILY,         // 生活用品
    OTHER          // 其他
}
