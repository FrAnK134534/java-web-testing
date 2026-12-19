package com.demo.service.impl;

import com.demo.dao.MessageDao;
import com.demo.dao.UserDao;
import com.demo.entity.Message;
import com.demo.entity.User;
import com.demo.entity.vo.MessageVo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageVoServiceImplTest {

    @Mock
    private MessageDao messageDao;

    @Mock
    private UserDao userDao;

    @InjectMocks
    private MessageVoServiceImpl messageVoService;

    @Test
    void returnMessageVoMapsRelatedEntities() {
        Message message = buildMessage(1, "u1", "hello", 2);
        User user = buildUser("u1", "Alice", "avatar.png");
        when(messageDao.findByMessageID(1)).thenReturn(message);
        when(userDao.findByUserID("u1")).thenReturn(user);

        MessageVo result = messageVoService.returnMessageVoByMessageID(1);

        assertEquals(1, result.getMessageID());
        assertEquals("u1", result.getUserID());
        assertEquals("hello", result.getContent());
        assertEquals(user.getUserName(), result.getUserName());
        assertEquals(user.getPicture(), result.getPicture());
        assertEquals(2, result.getState());
        assertSame(message.getTime(), result.getTime());
        verify(messageDao).findByMessageID(1);
        verify(userDao).findByUserID("u1");
    }

    @Test
    void returnVoMapsWholeList() {
        Message message1 = buildMessage(1, "u1", "hello", 2);
        Message message2 = buildMessage(2, "u2", "world", 1);
        User user1 = buildUser("u1", "Alice", "avatar1.png");
        User user2 = buildUser("u2", "Bob", "avatar2.png");
        when(messageDao.findByMessageID(1)).thenReturn(message1);
        when(messageDao.findByMessageID(2)).thenReturn(message2);
        when(userDao.findByUserID("u1")).thenReturn(user1);
        when(userDao.findByUserID("u2")).thenReturn(user2);

        List<MessageVo> result = messageVoService.returnVo(Arrays.asList(message1, message2));

        assertEquals(2, result.size());
        assertEquals("Alice", result.get(0).getUserName());
        assertEquals("Bob", result.get(1).getUserName());
        assertEquals(2, result.get(0).getState());
        assertEquals(1, result.get(1).getState());
    }

    @Test
    void returnMessageVoByMessageIdThrowsWhenMessageMissing() {
        when(messageDao.findByMessageID(99)).thenReturn(null);

        assertThrows(NullPointerException.class, () -> messageVoService.returnMessageVoByMessageID(99));
        verify(messageDao).findByMessageID(99);
        verifyNoInteractions(userDao);
    }

    @Test
    void returnMessageVoByMessageIdThrowsWhenUserMissing() {
        Message message = buildMessage(100, "u100", "content", 2);
        when(messageDao.findByMessageID(100)).thenReturn(message);
        when(userDao.findByUserID("u100")).thenReturn(null);

        assertThrows(NullPointerException.class, () -> messageVoService.returnMessageVoByMessageID(100));
        verify(messageDao).findByMessageID(100);
        verify(userDao).findByUserID("u100");
    }

    @Test
    void returnVoReturnsEmptyListForBoundaryInput() {
        List<MessageVo> result = messageVoService.returnVo(Collections.emptyList());

        assertTrue(result.isEmpty());
        verifyNoInteractions(messageDao, userDao);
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

    private static User buildUser(String userId, String userName, String picture) {
        User user = new User();
        user.setUserID(userId);
        user.setUserName(userName);
        user.setPicture(picture);
        return user;
    }
}
