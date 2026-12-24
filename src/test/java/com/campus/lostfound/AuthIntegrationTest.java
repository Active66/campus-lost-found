package com.campus.lostfound;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.repository.AppUserRepository;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.service.LostFoundItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 认证 / 权限 集成测试。
 * 演示账号：admin/Admin@123，alice、bob、carol/123456（见 DataInitializer）。
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired AppUserRepository userRepository;
    @Autowired LostFoundItemService itemService;

    private AppUser user(String username) {
        return userRepository.findByUsername(username).orElseThrow();
    }

    private MockHttpSession session(AppUser user) {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(AuthContext.SESSION_USER_ID, user.getId());
        return s;
    }

    /* ---------------- 认证 ---------------- */

    @Test
    void loginPageAndRegisterPageArePublic() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));
    }

    @Test
    void unauthenticatedUserIsRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/me"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/login?next=*"));
        mockMvc.perform(post("/items"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/login?next=*"));
    }

    @Test
    void loginWithValidCredentialsSucceedsAndBadCredentialsFail() throws Exception {
        MvcResult ok = mockMvc.perform(post("/login")
                        .param("username", "alice")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        assertNotNull(ok.getRequest().getSession(false));

        mockMvc.perform(post("/login")
                        .param("username", "alice")
                        .param("password", "wrong-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"));
    }

    /* ---------------- 权限 ---------------- */

    @Test
    void onlyOwnerOrAdminCanEditOrDelete() throws Exception {
        AppUser alice = user("alice");
        AppUser bob = user("bob");
        AppUser admin = user("admin");
        ItemForm form = ItemForm.builder()
                .itemName("权限测试物品")
                .category(ItemCategory.ELECTRONICS)
                .location("图书馆")
                .foundDate(LocalDate.of(2026, 12, 1))
                .contact("13900000000")
                .status(ItemStatus.LOST)
                .build();
        LostFoundItem item = itemService.create(form, alice);
        try {
            // 非作者 bob 访问编辑页：302 回到列表
            mockMvc.perform(get("/items/{id}/edit", item.getId()).session(session(bob)))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/items"));
            // 非作者 bob 提交删除：物品仍在
            mockMvc.perform(post("/items/{id}/delete", item.getId()).session(session(bob)))
                    .andExpect(status().is3xxRedirection());
            assertTrue(itemService.findById(item.getId()).isPresent());

            // 管理员可访问编辑页
            mockMvc.perform(get("/items/{id}/edit", item.getId()).session(session(admin)))
                    .andExpect(status().isOk());
            // 作者本人可访问编辑页
            mockMvc.perform(get("/items/{id}/edit", item.getId()).session(session(alice)))
                    .andExpect(status().isOk());
        } finally {
            itemService.delete(item.getId());
        }
    }

    @Test
    void adminAreaRejectsNonAdmin() throws Exception {
        AppUser bob = user("bob");
        AppUser admin = user("admin");
        mockMvc.perform(get("/admin").session(session(bob)))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items"));
        mockMvc.perform(get("/admin").session(session(admin)))
                .andExpect(status().isOk());
    }

    @Test
    void mePageRendersForLoggedInUser() throws Exception {
        AppUser alice = user("alice");
        mockMvc.perform(get("/me").session(session(alice)))
                .andExpect(status().isOk())
                .andExpect(view().name("me"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("李同学")));
    }
}
