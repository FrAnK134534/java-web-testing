package com.demo.integration;

import com.demo.dao.MessageDao;
import com.demo.dao.UserDao;
import com.demo.entity.Message;
import com.demo.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class RealDatabaseAdminControllerIntegrationTest extends DatabaseIntegrationTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDao userDao;

    @Autowired
    private MessageDao messageDao;

    @Test
    void userManageReadsPaginationFromRealDatabase() throws Exception {
        mockMvc.perform(get("/user_manage"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/user_manage"))
                .andExpect(model().attribute("total", 1));
    }

    @Test
    void checkUserIdDetectsExistingUserFromRealDatabase() throws Exception {
        mockMvc.perform(post("/checkUserID.do").param("userID", "it_user"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void addUserPersistsThroughAdminControllerIntoRealDatabase() throws Exception {
        mockMvc.perform(post("/addUser.do")
                        .param("userID", "admin_created_user")
                        .param("userName", "后台新增用户")
                        .param("password", "pw123456")
                        .param("email", "created@example.com")
                        .param("phone", "10000000000"))
                .andExpect(status().is3xxRedirection());

        User created = userDao.findByUserID("admin_created_user");
        assertNotNull(created);
        assertEquals("后台新增用户", created.getUserName());
    }

    @Test
    void passMessageUpdatesStateInRealDatabase() throws Exception {
        mockMvc.perform(post("/passMessage.do").param("messageID", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        Message message = messageDao.findByMessageID(1);
        assertNotNull(message);
        assertEquals(2, message.getState());
    }

    @Test
    void messageListReturnsPendingMessagesFromRealDatabase() throws Exception {
        mockMvc.perform(get("/messageList.do").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageID").value(1))
                .andExpect(jsonPath("$[0].userName").value("集成测试用户"))
                .andExpect(jsonPath("$[0].state").value(1));
    }
}
