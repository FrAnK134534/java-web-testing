package com.demo.integration;

import com.demo.dao.OrderDao;
import com.demo.dao.UserDao;
import com.demo.entity.Order;
import com.demo.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RealDatabaseUserControllerIntegrationTest extends DatabaseIntegrationTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDao userDao;

    @Autowired
    private OrderDao orderDao;

    @Test
    void loginCheckLoadsUserFromRealDatabaseAndStoresSession() throws Exception {
        mockMvc.perform(post("/loginCheck.do")
                        .param("userID", "it_user")
                        .param("password", "it_pass"))
                .andExpect(status().isOk())
                .andExpect(content().string("/index"))
                .andExpect(request().sessionAttribute("user", org.hamcrest.Matchers.hasProperty("userID", org.hamcrest.Matchers.is("it_user"))));
    }

    @Test
    void registerPersistsUserIntoRealDatabase() throws Exception {
        mockMvc.perform(post("/register.do")
                        .param("userID", "db_new_user")
                        .param("userName", "数据库新增用户")
                        .param("password", "pass123")
                        .param("email", "db@example.com")
                        .param("phone", "10000000000"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("login"));

        User saved = userDao.findByUserID("db_new_user");
        assertNotNull(saved);
        assertEquals("数据库新增用户", saved.getUserName());
        assertEquals("pass123", saved.getPassword());
    }

    @Test
    void addOrderCreatesRecordInRealDatabase() throws Exception {
        User loginUser = userDao.findByUserID("it_user");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", loginUser);

        mockMvc.perform(post("/addOrder.do")
                        .session(session)
                        .param("venueName", "场馆2")
                        .param("date", "2026-04-30")
                        .param("startTime", "2026-04-30 09:00")
                        .param("hours", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("order_manage"));

        Order latest = orderDao.findAll().stream()
                .max(Comparator.comparingInt(Order::getOrderID))
                .orElseThrow(() -> new AssertionError("order not created"));
        assertEquals("it_user", latest.getUserID());
        assertEquals(1, latest.getState());
        assertEquals(600, latest.getTotal());
        assertEquals(3, latest.getHours());
    }

    @Test
    void orderListReturnsJoinedVenueDataFromRealDatabase() throws Exception {
        User loginUser = userDao.findByUserID("it_user");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", loginUser);

        mockMvc.perform(get("/getOrderList.do")
                        .session(session)
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[0].userID").value("it_user"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[0].venueName").value("场馆3"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$[1].venueName").value("场馆2"));
    }
}
