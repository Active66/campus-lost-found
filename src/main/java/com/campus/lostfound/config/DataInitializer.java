package com.campus.lostfound.config;

import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.entity.UserRole;
import com.campus.lostfound.repository.AppUserRepository;
import com.campus.lostfound.repository.LostFoundItemRepository;
import com.campus.lostfound.security.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 初始化演示账号与示例数据：仅在物品表为空时写入。
 * 管理员：admin / Admin@123    普通用户：alice、bob、carol / 123456
 * 注意：写入的是原始业务数据（名称/地点/楼层/排号/座位号），切换语言不会影响这些内容。
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final LostFoundItemRepository repository;
    private final AppUserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @Override
    public void run(String... args) {
        AppUser admin = ensureUser("admin", "Admin@123", "管理员", UserRole.ADMIN);
        AppUser alice = ensureUser("alice", "123456", "李同学", UserRole.USER);
        AppUser bob = ensureUser("bob", "123456", "王同学", UserRole.USER);
        AppUser carol = ensureUser("carol", "123456", "张同学", UserRole.USER);

        // 已初始化的库不重复写入，避免用户自己发布的数据被覆盖
        if (repository.count() > 0) {
            return;
        }

        // 列顺序：名称, 类别, 地点, 楼层/区域, 排号, 座位号, 日期, 联系方式, 状态, 描述
        String[][] rows = {
                {"苹果手机", "ELECTRONICS", "图书馆三楼自习区", "3F 自习区", "A", "12", "2026-11-28", "13800138001", "LOST", "黑色 iPhone，屏幕有裂痕，内有重要资料"},
                {"蓝牙耳机", "ELECTRONICS", "第一食堂门口", "1F 大厅", "B", "03", "2026-11-30", "13800138002", "FOUND", "白色无线耳机一副，已清洁"},
                {"高等数学教材", "BOOKS", "教学楼A座201", "2F", "C", "05", "2026-12-01", "13800138003", "FOUND", "同济版高等数学上册，扉页有名字"},
                {"英语词典", "BOOKS", "图书馆一楼大厅", "1F 大厅", "A", "06", "2026-11-25", "13800138004", "LOST", "牛津英汉双解词典，封面蓝色"},
                {"校园一卡通", "CARD", "操场跑道旁", "跑道", "R", "08", "2026-12-02", "13800138005", "FOUND", "卡号尾号 6688，已交至保卫处"},
                {"身份证", "CARD", "校门口快递点", "快递区", "D", "02", "2026-11-29", "13800138006", "FOUND", "姓名张某某，请持学生证认领"},
                {"宿舍钥匙", "KEYS", "7号楼楼下", "1F 门厅", "A", "04", "2026-12-03", "13800138007", "LOST", "一串三把钥匙，挂有蓝色小熊挂件"},
                {"自行车钥匙", "KEYS", "地下车库入口", "B1 车位区", "A", "11", "2026-11-27", "13800138008", "FOUND", "银色钥匙一把"},
                {"红色围巾", "CLOTHING", "体育馆更衣室", "1F 更衣室", "C", "07", "2026-11-26", "13800138009", "LOST", "纯红色羊毛围巾"},
                {"黑色双肩包", "CLOTHING", "公交站台", "站台", "B", "02", "2026-12-04", "13800138010", "FOUND", "内有课本和水杯"},
                {"保温杯", "DAILY", "教学楼B座305", "3F", "B", "09", "2026-11-24", "13800138011", "FOUND", "不锈钢保温杯，杯身有爬山虎贴纸"},
                {"雨伞", "DAILY", "食堂二楼", "2F 就餐区", "D", "06", "2026-12-05", "13800138012", "LOST", "深蓝色折叠伞"},
                {"笔记本电脑", "ELECTRONICS", "图书馆电子阅览室", "电子阅览室", "B", "07", "2026-11-23", "13800138013", "CLAIMED", "银色轻薄本，已由失主领回"},
                {"充电器", "ELECTRONICS", "宿舍楼下", "1F 门厅", "B", "05", "2026-12-06", "13800138014", "FOUND", "安卓快充充电器及数据线"},
                {"笔记本", "BOOKS", "自习室", "3F 自习区", "E", "03", "2026-12-07", "13800138015", "FOUND", "空白笔记本一本"},
                {"水杯", "DAILY", "实验室", "2F", "A", "08", "2026-11-22", "13800138016", "CLAIMED", "透明玻璃杯，已认领"},
                {"门禁卡", "CARD", "南门", "门岗", "A", "01", "2026-12-01", "13800138017", "LOST", "学生宿舍门禁卡"},
                {"耳机盒", "ELECTRONICS", "图书馆", "1F 大厅", "C", "04", "2026-11-21", "13800138018", "CLAIMED", "耳机盒已归还"},
                {"手套", "CLOTHING", "操场", "看台", "S", "06", "2026-11-20", "13800138019", "FOUND", "灰色毛线手套一只"},
                {"U盘", "OTHER", "机房", "2F", "C", "10", "2026-12-02", "13800138020", "FOUND", "32G U盘，蓝色外壳"}
        };

        AppUser[] owners = {alice, bob, carol};
        for (int i = 0; i < rows.length; i++) {
            String[] row = rows[i];
            repository.save(LostFoundItem.builder()
                    .itemName(row[0])
                    .category(ItemCategory.valueOf(row[1]))
                    .location(row[2])
                    .floor(row[3])
                    .rowNo(row[4])
                    .seatNo(row[5])
                    .foundDate(LocalDate.parse(row[6]))
                    .contact(row[7])
                    .status(ItemStatus.valueOf(row[8]))
                    .description(row[9])
                    .postedBy(i % owners.length == 0 ? admin : owners[i % owners.length])
                    .build());
        }
    }

    private AppUser ensureUser(String username, String password, String displayName, UserRole role) {
        return userRepository.findByUsername(username).orElseGet(() ->
                userRepository.save(AppUser.builder()
                        .username(username)
                        .passwordHash(passwordHasher.hash(password))
                        .displayName(displayName)
                        .role(role)
                        .build()));
    }
}
