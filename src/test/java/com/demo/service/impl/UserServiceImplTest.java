package com.demo.service.impl;

import com.demo.dao.UserDao;
import com.demo.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void findByUserIdDelegatesToDao() {
        User user = buildUser(1, "u100", "Tom", "pwd", 0);
        when(userDao.findByUserID("u100")).thenReturn(user);

        User result = userService.findByUserID("u100");

        assertSame(user, result);
        verify(userDao).findByUserID("u100");
    }

    @Test
    void findByIdDelegatesToDao() {
        User user = buildUser(2, "u200", "Jerry", "pwd", 1);
        when(userDao.findById(2)).thenReturn(user);

        User result = userService.findById(2);

        assertSame(user, result);
        verify(userDao).findById(2);
    }

    @Test
    void findByUserIdPageDelegatesToAdminQuery() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> page = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(userDao.findAllByIsadmin(0, pageable)).thenReturn(page);

        Page<User> result = userService.findByUserID(pageable);

        assertSame(page, result);
        verify(userDao).findAllByIsadmin(0, pageable);
    }

    @Test
    void checkLoginDelegatesToDao() {
        User user = buildUser(3, "u300", "Alice", "secret", 0);
        when(userDao.findByUserIDAndPassword("u300", "secret")).thenReturn(user);

        User result = userService.checkLogin("u300", "secret");

        assertSame(user, result);
        verify(userDao).findByUserIDAndPassword("u300", "secret");
    }

    @Test
    void checkLoginReturnsNullForInvalidCredentials() {
        when(userDao.findByUserIDAndPassword("u300", "wrong")).thenReturn(null);

        User result = userService.checkLogin("u300", "wrong");

        assertNull(result);
        verify(userDao).findByUserIDAndPassword("u300", "wrong");
    }

    @Test
    void createSavesUserAndReturnsSize() {
        User user = buildUser(4, "u400", "Bob", "pwd", 0);
        when(userDao.findAll()).thenReturn(Arrays.asList(user));
        when(userDao.save(user)).thenReturn(user);

        int result = userService.create(user);

        assertEquals(1, result);
        verify(userDao).save(user);
        verify(userDao).findAll();
    }

    @Test
    void deleteByIdDelegatesToDao() {
        userService.delByID(5);

        verify(userDao).deleteById(5);
    }

    @Test
    void updateUserDelegatesToDao() {
        User user = buildUser(6, "u600", "Carol", "pwd", 0);
        when(userDao.save(user)).thenReturn(user);

        userService.updateUser(user);

        verify(userDao).save(user);
    }

    @Test
    void countUserIdDelegatesToDao() {
        when(userDao.countByUserID("u700")).thenReturn(2);

        int result = userService.countUserID("u700");

        assertEquals(2, result);
        verify(userDao).countByUserID("u700");
    }

    @Test
    void countUserIdReturnsZeroWhenUserDoesNotExist() {
        when(userDao.countByUserID("missing")).thenReturn(0);

        int result = userService.countUserID("missing");

        assertEquals(0, result);
        verify(userDao).countByUserID("missing");
    }

    private static User buildUser(int id, String userId, String userName, String password, int isAdmin) {
        User user = new User();
        user.setId(id);
        user.setUserID(userId);
        user.setUserName(userName);
        user.setPassword(password);
        user.setIsadmin(isAdmin);
        return user;
    }
}
