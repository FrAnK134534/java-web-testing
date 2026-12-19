package com.demo.service.impl;

import com.demo.dao.OrderDao;
import com.demo.dao.VenueDao;
import com.demo.entity.Order;
import com.demo.entity.Venue;
import com.demo.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderDao orderDao;

    @Mock
    private VenueDao venueDao;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void findByIdDelegatesToDao() {
        Order order = buildOrder(1, "u1", 10, OrderService.STATE_NO_AUDIT, 2, 100);
        when(orderDao.getOne(1)).thenReturn(order);

        Order result = orderService.findById(1);

        assertSame(order, result);
        verify(orderDao).getOne(1);
    }

    @Test
    void findDateOrderDelegatesToDao() {
        LocalDateTime start = LocalDateTime.of(2026, 3, 22, 10, 0);
        LocalDateTime end = start.plusDays(1);
        List<Order> orders = Collections.singletonList(buildOrder(2, "u2", 10, OrderService.STATE_WAIT, 1, 50));
        when(orderDao.findByVenueIDAndStartTimeIsBetween(10, start, end)).thenReturn(orders);

        List<Order> result = orderService.findDateOrder(10, start, end);

        assertSame(orders, result);
        verify(orderDao).findByVenueIDAndStartTimeIsBetween(10, start, end);
    }

    @Test
    void findUserOrderDelegatesToDao() {
        Pageable pageable = PageRequest.of(0, 5);
        Page<Order> page = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(orderDao.findAllByUserID("u1", pageable)).thenReturn(page);

        Page<Order> result = orderService.findUserOrder("u1", pageable);

        assertSame(page, result);
        verify(orderDao).findAllByUserID("u1", pageable);
    }

    @Test
    void updateOrderReusesExistingOrderAndRecalculatesTotal() {
        Venue venue = buildVenue(10, "Gym", 30);
        Order order = buildOrder(3, "old", 99, OrderService.STATE_REJECT, 1, 10);
        LocalDateTime startTime = LocalDateTime.of(2026, 3, 23, 8, 30);
        LocalDateTime before = LocalDateTime.now();
        when(venueDao.findByVenueName("Gym")).thenReturn(venue);
        when(orderDao.findByOrderID(3)).thenReturn(order);

        orderService.updateOrder(3, "Gym", startTime, 4, "u3");

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderDao).save(captor.capture());
        Order saved = captor.getValue();
        assertSame(order, saved);
        assertEquals(OrderService.STATE_NO_AUDIT, saved.getState());
        assertEquals(4, saved.getHours());
        assertEquals(10, saved.getVenueID());
        assertEquals("u3", saved.getUserID());
        assertEquals(120, saved.getTotal());
        assertEquals(startTime, saved.getStartTime());
        assertEquals(before.getYear(), saved.getOrderTime().getYear());
    }

    @Test
    void submitCreatesNewOrderFromVenueInfo() {
        Venue venue = buildVenue(11, "Pool", 25);
        LocalDateTime startTime = LocalDateTime.of(2026, 3, 24, 9, 0);
        when(venueDao.findByVenueName("Pool")).thenReturn(venue);

        orderService.submit("Pool", startTime, 2, "u4");

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderDao).save(captor.capture());
        Order saved = captor.getValue();
        assertEquals(OrderService.STATE_NO_AUDIT, saved.getState());
        assertEquals(2, saved.getHours());
        assertEquals(11, saved.getVenueID());
        assertEquals("u4", saved.getUserID());
        assertEquals(50, saved.getTotal());
        assertEquals(startTime, saved.getStartTime());
    }

    @Test
    void submitRejectsZeroHoursAtBoundary() {
        Venue venue = buildVenue(12, "Court", 40);
        LocalDateTime startTime = LocalDateTime.of(2026, 3, 25, 14, 0);
        when(venueDao.findByVenueName("Court")).thenReturn(venue);

        assertThrows(IllegalArgumentException.class,
                () -> orderService.submit("Court", startTime, 0, "u5"));
        verify(orderDao, never()).save(any(Order.class));
    }

    @Test
    void submitThrowsWhenVenueMissing() {
        LocalDateTime startTime = LocalDateTime.of(2026, 3, 25, 16, 0);
        when(venueDao.findByVenueName("MissingVenue")).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> orderService.submit("MissingVenue", startTime, 2, "u6"));
        verify(orderDao, never()).save(any(Order.class));
    }

    @Test
    void updateOrderThrowsWhenOrderMissing() {
        Venue venue = buildVenue(13, "Gym", 30);
        LocalDateTime startTime = LocalDateTime.of(2026, 3, 26, 10, 0);
        when(venueDao.findByVenueName("Gym")).thenReturn(venue);
        when(orderDao.findByOrderID(99)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> orderService.updateOrder(99, "Gym", startTime, 2, "u6"));
        verify(orderDao, never()).save(any(Order.class));
    }

    @Test
    void updateOrderRejectsNegativeHours() {
        Venue venue = buildVenue(13, "Gym", 30);
        LocalDateTime startTime = LocalDateTime.of(2026, 3, 26, 10, 0);
        when(venueDao.findByVenueName("Gym")).thenReturn(venue);
        when(orderDao.findByOrderID(99)).thenReturn(buildOrder(99, "u6", 13, OrderService.STATE_WAIT, 2, 60));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.updateOrder(99, "Gym", startTime, -1, "u6"));
        verify(orderDao, never()).save(any(Order.class));
    }

    @Test
    void deleteOrderDelegatesToDao() {
        orderService.delOrder(30);

        verify(orderDao).deleteById(30);
    }

    @Test
    void confirmOrderUpdatesState() {
        Order order = buildOrder(4, "u4", 11, OrderService.STATE_NO_AUDIT, 2, 50);
        when(orderDao.findByOrderID(4)).thenReturn(order);

        orderService.confirmOrder(4);

        verify(orderDao).updateState(OrderService.STATE_WAIT, 4);
    }

    @Test
    void confirmOrderMissingThrows() {
        when(orderDao.findByOrderID(5)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> orderService.confirmOrder(5));
        verify(orderDao, never()).updateState(eq(OrderService.STATE_WAIT), eq(5));
    }

    @Test
    void finishOrderUpdatesState() {
        Order order = buildOrder(6, "u6", 11, OrderService.STATE_WAIT, 2, 50);
        when(orderDao.findByOrderID(6)).thenReturn(order);

        orderService.finishOrder(6);

        verify(orderDao).updateState(OrderService.STATE_FINISH, 6);
    }

    @Test
    void finishOrderMissingThrows() {
        when(orderDao.findByOrderID(16)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> orderService.finishOrder(16));
        verify(orderDao, never()).updateState(eq(OrderService.STATE_FINISH), eq(16));
    }

    @Test
    void rejectOrderUpdatesState() {
        Order order = buildOrder(7, "u7", 11, OrderService.STATE_NO_AUDIT, 2, 50);
        when(orderDao.findByOrderID(7)).thenReturn(order);

        orderService.rejectOrder(7);

        verify(orderDao).updateState(OrderService.STATE_REJECT, 7);
    }

    @Test
    void rejectOrderMissingThrows() {
        when(orderDao.findByOrderID(17)).thenReturn(null);

        assertThrows(RuntimeException.class, () -> orderService.rejectOrder(17));
        verify(orderDao, never()).updateState(eq(OrderService.STATE_REJECT), eq(17));
    }

    @Test
    void findNoAuditOrderDelegatesToDao() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Order> page = new PageImpl<>(Collections.emptyList(), pageable, 0);
        when(orderDao.findAllByState(OrderService.STATE_NO_AUDIT, pageable)).thenReturn(page);

        Page<Order> result = orderService.findNoAuditOrder(pageable);

        assertSame(page, result);
        verify(orderDao).findAllByState(OrderService.STATE_NO_AUDIT, pageable);
    }

    @Test
    void findAuditOrderDelegatesToDao() {
        List<Order> orders = Collections.singletonList(buildOrder(8, "u8", 12, OrderService.STATE_WAIT, 2, 50));
        when(orderDao.findAudit(OrderService.STATE_WAIT, OrderService.STATE_FINISH)).thenReturn(orders);

        List<Order> result = orderService.findAuditOrder();

        assertSame(orders, result);
        verify(orderDao).findAudit(OrderService.STATE_WAIT, OrderService.STATE_FINISH);
    }

    private static Order buildOrder(int id, String userId, int venueId, int state, int hours, int total) {
        Order order = new Order();
        order.setOrderID(id);
        order.setUserID(userId);
        order.setVenueID(venueId);
        order.setState(state);
        order.setHours(hours);
        order.setTotal(total);
        order.setOrderTime(LocalDateTime.of(2026, 3, 22, 12, 0));
        order.setStartTime(LocalDateTime.of(2026, 3, 22, 13, 0));
        return order;
    }

    private static Venue buildVenue(int id, String name, int price) {
        Venue venue = new Venue();
        venue.setVenueID(id);
        venue.setVenueName(name);
        venue.setPrice(price);
        return venue;
    }
}
