package com.demo.controller.user;

import com.demo.entity.Message;
import com.demo.entity.User;
import com.demo.entity.vo.MessageVo;
import com.demo.exception.LoginException;
import com.demo.service.MessageService;
import com.demo.service.MessageVoService;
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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
class MessageControllerTest {

    @Mock
    private MessageService messageService;

    @Mock
    private MessageVoService messageVoService;

    @InjectMocks
    private MessageController controller;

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
    void messageListReturnsViewForLoggedInUser() throws Exception {
        Pageable publicPageable = PageRequest.of(0, 5, Sort.by("time").descending());
        Pageable userPageable = PageRequest.of(0, 5, Sort.by("time").descending());
        User user = buildUser("u1");
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", user);
        Message message = buildMessage(1, "u1", "hello", 2);
        MessageVo messageVo = buildVo(1, "u1", "hello", 2);
        List<Message> messages = Collections.singletonList(message);

        when(messageService.findPassState(publicPageable)).thenReturn(new PageImpl<>(messages, publicPageable, 6));
        when(messageVoService.returnVo(messages)).thenReturn(Collections.singletonList(messageVo));
        when(messageService.findByUser("u1", userPageable)).thenReturn(new PageImpl<>(messages, userPageable, 6));

        mockMvc.perform(get("/message_list").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("message_list"))
                .andExpect(model().attribute("total", 2))
                .andExpect(model().attribute("user_total", 2));

        verify(messageService).findPassState(publicPageable);
        verify(messageVoService).returnVo(messages);
        verify(messageService).findByUser("u1", userPageable);
    }

    @Test
    void messageListThrowsWhenUserNotLoggedIn() {
        Pageable publicPageable = PageRequest.of(0, 5, Sort.by("time").descending());
        List<Message> messages = Collections.singletonList(buildMessage(1, "u1", "hello", 2));
        when(messageService.findPassState(publicPageable)).thenReturn(new PageImpl<>(messages, publicPageable, 1));
        when(messageVoService.returnVo(messages)).thenReturn(Collections.singletonList(buildVo(1, "u1", "hello", 2)));

        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(get("/message_list")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void getMessageListReturnsVoJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 5, Sort.by("time").descending());
        Message message = buildMessage(2, "u2", "public", 2);
        MessageVo vo = buildVo(2, "u2", "public", 2);
        List<Message> messages = Collections.singletonList(message);

        when(messageService.findPassState(pageable)).thenReturn(new PageImpl<>(messages, pageable, 1));
        when(messageVoService.returnVo(messages)).thenReturn(Collections.singletonList(vo));

        mockMvc.perform(get("/message/getMessageList").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageID").value(2))
                .andExpect(jsonPath("$[0].userName").value("Alice"))
                .andExpect(jsonPath("$[0].state").value(2));

        verify(messageService).findPassState(pageable);
        verify(messageVoService).returnVo(messages);
    }

    @Test
    void userMessageListReturnsCurrentUserMessages() throws Exception {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("time").descending());
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u3"));
        Message message = buildMessage(3, "u3", "private", 1);
        MessageVo vo = buildVo(3, "u3", "private", 1);
        List<Message> messages = Collections.singletonList(message);

        when(messageService.findByUser("u3", pageable)).thenReturn(new PageImpl<>(messages, pageable, 1));
        when(messageVoService.returnVo(messages)).thenReturn(Collections.singletonList(vo));

        mockMvc.perform(get("/message/findUserList").param("page", "1").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageID").value(3))
                .andExpect(jsonPath("$[0].userID").value("u3"));

        verify(messageService).findByUser("u3", pageable);
        verify(messageVoService).returnVo(messages);
    }

    @Test
    void userMessageListThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(get("/message/findUserList").param("page", "1")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void sendMessageCreatesMessageAndRedirectsForLoggedInUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u1"));

        mockMvc.perform(post("/sendMessage")
                        .session(session)
                        .param("userID", "spoofed")
                        .param("content", "hello world"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/message_list"));

        ArgumentCaptor<Message> messageCaptor = ArgumentCaptor.forClass(Message.class);
        verify(messageService).create(messageCaptor.capture());
        Message created = messageCaptor.getValue();
        assertEquals("u1", created.getUserID());
        assertEquals("hello world", created.getContent());
        assertEquals(1, created.getState());
        assertNotNull(created.getTime());
    }

    @Test
    void sendMessageThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(post("/sendMessage")
                .param("userID", "u1")
                .param("content", "hello world")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void modifyMessageUpdatesEntityAndReturnsTrueForOwner() throws Exception {
        Message message = buildMessage(7, "u7", "old", 2);
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u7"));
        when(messageService.findById(7)).thenReturn(message);

        mockMvc.perform(post("/modifyMessage.do")
                        .session(session)
                        .param("messageID", "7")
                        .param("content", "updated"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        assertEquals("updated", message.getContent());
        assertEquals(1, message.getState());
        assertNotNull(message.getTime());
        verify(messageService).findById(7);
        verify(messageService).update(message);
    }

    @Test
    void modifyMessageThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(post("/modifyMessage.do")
                .param("messageID", "7")
                .param("content", "updated")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void deleteMessageInvokesServiceAndReturnsTrueForOwner() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u9"));

        mockMvc.perform(post("/delMessage.do").session(session).param("messageID", "9"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(messageService).delById(9);
    }

    @Test
    void deleteMessageThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(post("/delMessage.do").param("messageID", "9")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    private static User buildUser(String userId) {
        User user = new User();
        user.setUserID(userId);
        return user;
    }

    private static Message buildMessage(int id, String userId, String content, int state) {
        Message message = new Message();
        message.setMessageID(id);
        message.setUserID(userId);
        message.setContent(content);
        message.setTime(LocalDateTime.of(2026, 3, 20, 10, 0));
        message.setState(state);
        return message;
    }

    private static MessageVo buildVo(int id, String userId, String content, int state) {
        return new MessageVo(id, userId, content, LocalDateTime.of(2026, 3, 20, 10, 0), "Alice", "avatar.png", state);
    }
}
