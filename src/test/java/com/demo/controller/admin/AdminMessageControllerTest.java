package com.demo.controller.admin;

import com.demo.entity.Message;
import com.demo.entity.vo.MessageVo;
import com.demo.service.MessageService;
import com.demo.service.MessageVoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class AdminMessageControllerTest {

    @Mock
    private MessageService messageService;

    @Mock
    private MessageVoService messageVoService;

    @InjectMocks
    private AdminMessageController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void messageManageAddsTotalPagesToModel() throws Exception {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("time").descending());
        Page<Message> page = new PageImpl<>(Collections.emptyList(), pageable, 21);
        when(messageService.findWaitState(pageable)).thenReturn(page);

        mockMvc.perform(get("/message_manage"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/message_manage"))
                .andExpect(model().attribute("total", 3));

        verify(messageService).findWaitState(pageable);
    }

    @Test
    void messageListReturnsVoJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 10, Sort.by("time").descending());
        Message message = buildMessage(1, "u1", "hello", 1);
        MessageVo vo = buildVo(1, "u1", "hello", "Alice", "avatar.png", 1);
        when(messageService.findWaitState(pageable)).thenReturn(new PageImpl<>(Collections.singletonList(message), pageable, 1));
        when(messageVoService.returnVo(Collections.singletonList(message))).thenReturn(Collections.singletonList(vo));

        mockMvc.perform(get("/messageList.do").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageID").value(1))
                .andExpect(jsonPath("$[0].userName").value("Alice"))
                .andExpect(jsonPath("$[0].state").value(1));

        verify(messageService).findWaitState(pageable);
        verify(messageVoService).returnVo(Collections.singletonList(message));
    }

    @Test
    void messageListRejectsZeroPageBoundary() {
        Exception exception = assertThrows(Exception.class,
                () -> mockMvc.perform(get("/messageList.do").param("page", "0")));

        assertTrue(rootCause(exception) instanceof IllegalArgumentException);
    }

    @Test
    void passMessageInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(post("/passMessage.do").param("messageID", "7"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(messageService).confirmMessage(7);
    }

    @Test
    void passMessagePropagatesServiceFailureForMissingMessage() {
        doThrow(new RuntimeException("留言不存在")).when(messageService).confirmMessage(404);

        Exception exception = assertThrows(Exception.class,
                () -> mockMvc.perform(post("/passMessage.do").param("messageID", "404")));

        assertTrue(rootCause(exception) instanceof RuntimeException);
        assertTrue(rootCause(exception).getMessage().contains("留言不存在"));
        verify(messageService).confirmMessage(404);
    }

    @Test
    void rejectMessageInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(post("/rejectMessage.do").param("messageID", "8"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(messageService).rejectMessage(8);
    }

    @Test
    void deleteMessageInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(get("/delMessage.do").param("messageID", "9"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(messageService).delById(9);
    }

    private static Message buildMessage(int id, String userId, String content, int state) {
        Message message = new Message();
        message.setMessageID(id);
        message.setUserID(userId);
        message.setContent(content);
        message.setTime(LocalDateTime.of(2026, 3, 22, 11, 0));
        message.setState(state);
        return message;
    }

    private static MessageVo buildVo(int id, String userId, String content, String userName, String picture, int state) {
        return new MessageVo(id, userId, content, LocalDateTime.of(2026, 3, 22, 11, 0), userName, picture, state);
    }

    private static Throwable rootCause(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }
}
