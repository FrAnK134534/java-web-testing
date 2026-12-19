package com.demo.service.impl;

import com.demo.dao.MessageDao;
import com.demo.entity.Message;
import com.demo.service.MessageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageDao messageDao;

    @InjectMocks
    private MessageServiceImpl messageService;

    @Test
    void findByIdDelegatesToDao() {
        Message message = buildMessage(1, "u1", "hello", MessageService.STATE_NO_AUDIT);
        when(messageDao.getOne(1)).thenReturn(message);

        Message result = messageService.findById(1);

        assertSame(message, result);
        verify(messageDao).getOne(1);
    }

    @Test
    void findByUserDelegatesToDao() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Message> page = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(messageDao.findAllByUserID("u1", pageable)).thenReturn(page);

        Page<Message> result = messageService.findByUser("u1", pageable);

        assertSame(page, result);
        verify(messageDao).findAllByUserID("u1", pageable);
    }

    @Test
    void createReturnsSavedMessageId() {
        Message message = buildMessage(8, "u8", "content", MessageService.STATE_NO_AUDIT);
        when(messageDao.save(message)).thenReturn(message);

        int result = messageService.create(message);

        assertEquals(8, result);
        verify(messageDao).save(message);
    }

    @Test
    void deleteByIdDelegatesToDao() {
        messageService.delById(7);

        verify(messageDao).deleteById(7);
    }

    @Test
    void updateDelegatesToDao() {
        Message message = buildMessage(9, "u9", "update", MessageService.STATE_PASS);
        when(messageDao.save(message)).thenReturn(message);

        messageService.update(message);

        verify(messageDao).save(message);
    }

    @Test
    void confirmMessageUpdatesState() {
        Message message = buildMessage(10, "u10", "approve", MessageService.STATE_NO_AUDIT);
        when(messageDao.findByMessageID(10)).thenReturn(message);

        messageService.confirmMessage(10);

        verify(messageDao).updateState(MessageService.STATE_PASS, 10);
    }

    @Test
    void confirmMessageMissingThrows() {
        when(messageDao.findByMessageID(11)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> messageService.confirmMessage(11));
        verify(messageDao, never()).updateState(eq(MessageService.STATE_PASS), eq(11));
    }

    @Test
    void rejectMessageUpdatesState() {
        Message message = buildMessage(12, "u12", "reject", MessageService.STATE_NO_AUDIT);
        when(messageDao.findByMessageID(12)).thenReturn(message);

        messageService.rejectMessage(12);

        verify(messageDao).updateState(MessageService.STATE_REJECT, 12);
    }

    @Test
    void rejectMessageMissingThrows() {
        when(messageDao.findByMessageID(13)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> messageService.rejectMessage(13));
        verify(messageDao, never()).updateState(eq(MessageService.STATE_REJECT), eq(13));
    }

    @Test
    void findWaitStateDelegatesToDao() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Message> page = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(messageDao.findAllByState(MessageService.STATE_NO_AUDIT, pageable)).thenReturn(page);

        Page<Message> result = messageService.findWaitState(pageable);

        assertSame(page, result);
        verify(messageDao).findAllByState(MessageService.STATE_NO_AUDIT, pageable);
    }

    @Test
    void findPassStateDelegatesToDao() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Message> page = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(messageDao.findAllByState(MessageService.STATE_PASS, pageable)).thenReturn(page);

        Page<Message> result = messageService.findPassState(pageable);

        assertSame(page, result);
        verify(messageDao).findAllByState(MessageService.STATE_PASS, pageable);
    }

    private static Message buildMessage(int id, String userId, String content, int state) {
        Message message = new Message();
        message.setMessageID(id);
        message.setUserID(userId);
        message.setContent(content);
        message.setTime(LocalDateTime.of(2026, 3, 22, 10, 0));
        message.setState(state);
        return message;
    }
}
