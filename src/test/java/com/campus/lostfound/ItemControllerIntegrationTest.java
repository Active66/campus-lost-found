package com.campus.lostfound;

import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.repository.AppUserRepository;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.service.LostFoundItemService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 集成测试：覆盖列表分页、中英切换、校验提示、CRUD 全流程、分类/状态检索。
 */
@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LostFoundItemService service;

    @Autowired
    private AppUserRepository userRepository;

    /** 构造一个已登录 alice 的会话，用于通过权限拦截 */
    private MockHttpSession loggedInSession() {
        AppUser alice = userRepository.findByUsername("alice").orElseThrow();
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(AuthContext.SESSION_USER_ID, alice.getId());
        return session;
    }

    /** 默认语言为简体中文，页面文案全部来自资源文件 */
    @Test
    void listPageRendersInChineseByDefault() throws Exception {
        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("items/list"))
                .andExpect(content().string(containsString("校园失物招领系统")))
                .andExpect(content().string(containsString("失物招领信息")));
    }

    /** ?lang=en_US 一键切换；业务数据保持原样，不随语言翻译 */
    @Test
    void languageSwitchToEnglishKeepsBusinessDataUnchanged() throws Exception {
        Cookie enCookie = switchTo("en_US");
        assertNotNull(enCookie);

        mockMvc.perform(get("/items").param("keyword", "苹果手机").cookie(enCookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Campus Lost and Found")))
                .andExpect(content().string(containsString("Item Name")))
                .andExpect(content().string(containsString("苹果手机")))     // 数据未被翻译
                .andExpect(content().string(containsString("Electronics"))); // 枚举展示名已本地化
    }

    /** 校验提示随语言切换：同一份表单，中英文错误文案不同 */
    @Test
    void validationMessagesFollowCurrentLocale() throws Exception {
        mockMvc.perform(blankNamePost())
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(content().string(containsString("物品名称不能为空")));

        Cookie enCookie = switchTo("en_US");
        mockMvc.perform(blankNamePost().cookie(enCookie))
                .andExpect(status().isOk())
                .andExpect(view().name("items/form"))
                .andExpect(content().string(containsString("Item name is required")));
    }

    /** 日期显示格式随语言切换，底层 LocalDate 数据不变 */
    @Test
    void dateFormatFollowsCurrentLocale() throws Exception {
        mockMvc.perform(get("/items").param("keyword", "苹果手机"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("2026年11月28日")));

        Cookie enCookie = switchTo("en_US");
        mockMvc.perform(get("/items").param("keyword", "苹果手机").cookie(enCookie))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nov 28, 2026")));
    }

    /** 新增 → 详情 → 编辑回显 → 编辑提交 → 删除 全流程 */
    @Test
    void createEditDeleteFlow() throws Exception {
        long before = service.count();
        String name = "测试物品ABC";

        mockMvc.perform(validPost(name))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));
        assertEquals(before + 1, service.count());

        Page<LostFoundItem> found = service.search(name, null, null, PageRequest.of(0, 10));
        assertEquals(1, found.getTotalElements());
        LostFoundItem item = found.getContent().get(0);

        mockMvc.perform(get("/items/{id}", item.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(name)));

        mockMvc.perform(get("/items/{id}/edit", item.getId()).session(loggedInSession()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(name))); // 编辑回显

        mockMvc.perform(post("/items/{id}/edit", item.getId())
                        .session(loggedInSession())
                        .param("itemName", "测试物品ABC-已修改")
                        .param("category", "BOOKS")
                        .param("location", "教学楼")
                        .param("foundDate", "2026-12-01")
                        .param("contact", "13900000000")
                        .param("status", "FOUND"))
                .andExpect(status().is3xxRedirection());

        assertEquals("测试物品ABC-已修改",
                service.findById(item.getId()).orElseThrow().getItemName());
        assertEquals(ItemCategory.BOOKS, service.findById(item.getId()).orElseThrow().getCategory());

        mockMvc.perform(post("/items/{id}/delete", item.getId()).session(loggedInSession()))
                .andExpect(status().is3xxRedirection());

        assertEquals(before, service.count());
        assertTrue(service.findById(item.getId()).isEmpty());
    }

    /** 类别 / 状态筛选 + Pageable 分页 */
    @Test
    void searchAndPaginationWork() throws Exception {
        Page<LostFoundItem> page = service.search(null, ItemCategory.ELECTRONICS, null, PageRequest.of(0, 5));
        assertEquals(5, page.getContent().size());
        assertTrue(page.getContent().stream()
                .allMatch(i -> i.getCategory() == ItemCategory.ELECTRONICS));
        assertTrue(page.getTotalElements() >= 5);

        mockMvc.perform(get("/items").param("category", "ELECTRONICS").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("电子产品")));

        Page<LostFoundItem> claimed = service.search(null, null, ItemStatus.CLAIMED, PageRequest.of(0, 20));
        assertTrue(claimed.getTotalElements() >= 3);
        assertTrue(claimed.getContent().stream()
                .allMatch(i -> i.getStatus() == ItemStatus.CLAIMED));
    }

    /** 精确位置字段可保存、回显，并在详情页展示 */
    @Test
    void preciseLocationPersistsAndRenders() throws Exception {
        long before = service.count();
        String name = "定位测试物品";

        mockMvc.perform(post("/items")
                        .session(loggedInSession())
                        .param("itemName", name)
                        .param("category", "BOOKS")
                        .param("location", "图书馆三楼自习区")
                        .param("floor", "3F 自习区")
                        .param("rowNo", "B")
                        .param("seatNo", "18")
                        .param("foundDate", "2026-12-01")
                        .param("contact", "13900000000")
                        .param("status", "FOUND"))
                .andExpect(status().is3xxRedirection());

        LostFoundItem item = service.search(name, null, null, PageRequest.of(0, 10))
                .getContent().get(0);
        assertEquals("3F 自习区", item.getFloor());
        assertEquals("B", item.getRowNo());
        assertEquals("18", item.getSeatNo());

        mockMvc.perform(get("/items/{id}", item.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("精确位置")))
                .andExpect(content().string(containsString("18")));

        mockMvc.perform(get("/items/{id}/edit", item.getId()).session(loggedInSession()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("3F 自习区")));

        service.delete(item.getId());
        assertEquals(before, service.count());
    }

    /* ---------------- 辅助方法 ---------------- */

    private Cookie switchTo(String lang) throws Exception {
        MvcResult result = mockMvc.perform(get("/items").param("lang", lang)).andReturn();
        assertEquals(200, result.getResponse().getStatus());
        return result.getResponse().getCookie("lang_pref");
    }

    private MockHttpServletRequestBuilder blankNamePost() {
        return post("/items")
                .session(loggedInSession())
                .param("itemName", "")
                .param("category", "ELECTRONICS")
                .param("location", "图书馆")
                .param("foundDate", "2026-12-01")
                .param("contact", "13800000000")
                .param("status", "LOST");
    }

    private MockHttpServletRequestBuilder validPost(String name) {
        return post("/items")
                .session(loggedInSession())
                .param("itemName", name)
                .param("category", "ELECTRONICS")
                .param("location", "图书馆")
                .param("foundDate", "2026-12-01")
                .param("contact", "13800000000")
                .param("status", "LOST");
    }
}
