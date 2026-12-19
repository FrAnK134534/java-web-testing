package com.demo.controller.admin;

import com.demo.entity.User;
import com.demo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private AdminUserController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void userManageReturnsViewAndTotalPages() throws Exception {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("id").ascending());
        User user = buildUser(1, "u1", "Alice");

        when(userService.findByUserID(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(user), pageable, 21));

        mockMvc.perform(get("/user_manage"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user_manage"))
                .andExpect(model().attribute("total", 3));

        verify(userService).findByUserID(pageable);
    }

    @Test
    void userAddReturnsView() throws Exception {
        mockMvc.perform(get("/user_add"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user_add"));
    }

    @Test
    void userListReturnsJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 10, Sort.by("id").ascending());
        User user = buildUser(2, "u2", "Bob");

        when(userService.findByUserID(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(user), pageable, 1));

        mockMvc.perform(get("/userList.do").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].userID").value("u2"))
                .andExpect(jsonPath("$[0].userName").value("Bob"));

        verify(userService).findByUserID(pageable);
    }

    @Test
    void userEditAddsUserToModel() throws Exception {
        User user = buildUser(5, "u5", "Eve");
        when(userService.findById(5)).thenReturn(user);

        mockMvc.perform(get("/user_edit").param("id", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user_edit"))
                .andExpect(model().attribute("user", user));

        verify(userService).findById(5);
    }

    @Test
    void modifyUserUpdatesExistingUserAndRedirects() throws Exception {
        User user = buildUser(6, "old001", "Old Name");
        when(userService.findByUserID("old001")).thenReturn(user);

        mockMvc.perform(post("/modifyUser.do")
                        .param("userID", "new001")
                        .param("oldUserID", "old001")
                        .param("userName", "New Name")
                        .param("password", "newPass")
                        .param("email", "new@example.com")
                        .param("phone", "10008888888"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("user_manage"));

        assertEquals("new001", user.getUserID());
        assertEquals("New Name", user.getUserName());
        assertEquals("newPass", user.getPassword());
        assertEquals("new@example.com", user.getEmail());
        assertEquals("10008888888", user.getPhone());
        verify(userService).findByUserID("old001");
        verify(userService).updateUser(user);
    }

    @Test
    void addUserCreatesUserAndRedirects() throws Exception {
        mockMvc.perform(post("/addUser.do")
                        .param("userID", "u100")
                        .param("userName", "Tom")
                        .param("password", "123456")
                        .param("email", "tom@example.com")
                        .param("phone", "10007777777"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("user_manage"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).create(userCaptor.capture());
        User createdUser = userCaptor.getValue();
        assertEquals("u100", createdUser.getUserID());
        assertEquals("Tom", createdUser.getUserName());
        assertEquals("123456", createdUser.getPassword());
        assertEquals("tom@example.com", createdUser.getEmail());
        assertEquals("10007777777", createdUser.getPhone());
        assertEquals("", createdUser.getPicture());
    }

    @Test
    void checkUserIdReturnsTrueWhenAvailable() throws Exception {
        when(userService.countUserID("newUser")).thenReturn(0);

        mockMvc.perform(post("/checkUserID.do").param("userID", "newUser"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(userService).countUserID("newUser");
    }

    @Test
    void checkUserIdReturnsFalseWhenDuplicate() throws Exception {
        when(userService.countUserID("exists")).thenReturn(2);

        mockMvc.perform(post("/checkUserID.do").param("userID", "exists"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(userService).countUserID("exists");
    }

    @Test
    void deleteUserInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(post("/delUser.do").param("id", "6"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(userService).delByID(6);
    }

    private static User buildUser(int id, String userId, String userName) {
        User user = new User();
        user.setId(id);
        user.setUserID(userId);
        user.setUserName(userName);
        user.setPassword("123456");
        user.setEmail("user@example.com");
        user.setPhone("10006666666");
        user.setPicture("");
        return user;
    }
}
