package com.demo.controller.user;

import com.demo.entity.User;
import com.demo.service.UserService;
import com.demo.utils.FileUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    void signUpReturnsView() throws Exception {
        mockMvc.perform(get("/signup"))
                .andExpect(status().isOk())
                .andExpect(view().name("signup"));
    }

    @Test
    void loginReturnsView() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    void loginCheckReturnsIndexForNormalUser() throws Exception {
        User user = buildUser(1, "u1", "Alice", 0);
        when(userService.checkLogin("u1", "123456")).thenReturn(user);

        mockMvc.perform(post("/loginCheck.do")
                        .param("userID", "u1")
                        .param("password", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string("/index"))
                .andExpect(request().sessionAttribute("user", user));

        verify(userService).checkLogin("u1", "123456");
    }

    @Test
    void loginCheckReturnsAdminIndexForAdmin() throws Exception {
        User admin = buildUser(2, "admin", "Root", 1);
        when(userService.checkLogin("admin", "admin")).thenReturn(admin);

        mockMvc.perform(post("/loginCheck.do")
                        .param("userID", "admin")
                        .param("password", "admin"))
                .andExpect(status().isOk())
                .andExpect(content().string("/admin_index"))
                .andExpect(request().sessionAttribute("admin", admin));

        verify(userService).checkLogin("admin", "admin");
    }

    @Test
    void loginCheckReturnsFalseWhenLoginFails() throws Exception {
        when(userService.checkLogin("u1", "wrong")).thenReturn(null);

        mockMvc.perform(post("/loginCheck.do")
                        .param("userID", "u1")
                        .param("password", "wrong"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(userService).checkLogin("u1", "wrong");
    }

    @Test
    void registerCreatesUserAndRedirects() throws Exception {
        mockMvc.perform(post("/register.do")
                        .param("userID", "u100")
                        .param("userName", "Tom")
                        .param("password", "123456")
                        .param("email", "tom@example.com")
                        .param("phone", "10007777777"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("login"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).create(userCaptor.capture());
        User createdUser = userCaptor.getValue();
        assertEquals("u100", createdUser.getUserID());
        assertEquals("Tom", createdUser.getUserName());
        assertEquals("", createdUser.getPicture());
    }

    @Test
    void logoutClearsUserSessionAndRedirects() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser(3, "u3", "Bob", 0));

        mockMvc.perform(get("/logout.do").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/index"))
                .andExpect(request().sessionAttributeDoesNotExist("user"));
    }

    @Test
    void quitClearsAdminSessionAndRedirects() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("admin", buildUser(4, "admin", "Root", 1));

        mockMvc.perform(get("/quit.do").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/index"))
                .andExpect(request().sessionAttributeDoesNotExist("admin"));
    }

    @Test
    void updateUserWithEmptyPictureKeepsPasswordAndRedirects() throws Exception {
        MockMultipartFile emptyPicture =
                new MockMultipartFile("picture", "", "application/octet-stream", new byte[0]);
        MockHttpSession session = new MockHttpSession();
        User user = buildUser(5, "u5", "Eve", 0);
        session.setAttribute("user", user);
        when(userService.findByUserID("u5")).thenReturn(user);

        MvcResult result = mockMvc.perform(multipart("/updateUser.do")
                        .file(emptyPicture)
                        .session(session)
                        .param("userName", "Eve New")
                        .param("userID", "u5")
                        .param("passwordNew", "")
                        .param("email", "eve@example.com")
                        .param("phone", "10008888888"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("user_info"))
                .andReturn();

        assertEquals("Eve New", user.getUserName());
        assertEquals("123456", user.getPassword());
        assertEquals("eve@example.com", user.getEmail());
        assertEquals("10008888888", user.getPhone());
        assertSame(user, result.getRequest().getSession().getAttribute("user"));
        verify(userService).findByUserID("u5");
        verify(userService).updateUser(user);
    }

    @Test
    void updateUserWithPictureUpdatesPicturePath() throws Exception {
        MockMultipartFile picture =
                new MockMultipartFile("picture", "avatar.png", "image/png", "img".getBytes());
        MockHttpSession session = new MockHttpSession();
        User user = buildUser(6, "u6", "Mike", 0);
        session.setAttribute("user", user);
        when(userService.findByUserID("u6")).thenReturn(user);

        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.saveUserFile(any())).thenReturn("file/user/mock-avatar.png");

            mockMvc.perform(multipart("/updateUser.do")
                            .file(picture)
                            .session(session)
                            .param("userName", "Mike New")
                            .param("userID", "u6")
                            .param("passwordNew", "new123")
                            .param("email", "mike@example.com")
                            .param("phone", "10009999999"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("user_info"));
        }

        assertEquals("Mike New", user.getUserName());
        assertEquals("new123", user.getPassword());
        assertEquals("file/user/mock-avatar.png", user.getPicture());
        verify(userService).findByUserID("u6");
        verify(userService).updateUser(user);
    }

    @Test
    void checkPasswordReturnsTrueWhenPasswordMatches() throws Exception {
        when(userService.findByUserID("u1")).thenReturn(buildUser(1, "u1", "Alice", 0));

        mockMvc.perform(get("/checkPassword.do")
                        .param("userID", "u1")
                        .param("password", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(userService).findByUserID("u1");
    }

    @Test
    void checkPasswordReturnsFalseWhenPasswordDiffers() throws Exception {
        when(userService.findByUserID("u1")).thenReturn(buildUser(1, "u1", "Alice", 0));

        mockMvc.perform(get("/checkPassword.do")
                        .param("userID", "u1")
                        .param("password", "wrong"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void checkPasswordReturnsFalseWhenUserDoesNotExist() throws Exception {
        when(userService.findByUserID("missing-user")).thenReturn(null);

        mockMvc.perform(get("/checkPassword.do")
                        .param("userID", "missing-user")
                        .param("password", "123456"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void userInfoReturnsView() throws Exception {
        mockMvc.perform(get("/user_info"))
                .andExpect(status().isOk())
                .andExpect(view().name("user_info"));
    }

    private static User buildUser(int id, String userId, String userName, int isAdmin) {
        User user = new User();
        user.setId(id);
        user.setUserID(userId);
        user.setUserName(userName);
        user.setPassword("123456");
        user.setEmail("user@example.com");
        user.setPhone("10006666666");
        user.setIsadmin(isAdmin);
        user.setPicture("");
        return user;
    }
}
