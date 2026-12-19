package com.demo.service.impl;

import com.demo.dao.OrderDao;
import com.demo.dao.VenueDao;
import com.demo.entity.Order;
import com.demo.entity.Venue;
import com.demo.entity.vo.OrderVo;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderVoServiceImplTest {

    @Mock
    private OrderDao orderDao;

    @Mock
    private VenueDao venueDao;

    @InjectMocks
    private OrderVoServiceImpl orderVoService;

    @Test
    void returnOrderVoByOrderIdMapsRelatedEntities() {
        Order order = buildOrder(1, "u1", 10, 2, 3, 180);
        Venue venue = buildVenue(10, "Gym");
        when(orderDao.findByOrderID(1)).thenReturn(order);
        when(venueDao.findByVenueID(10)).thenReturn(venue);

        OrderVo result = orderVoService.returnOrderVoByOrderID(1);

        assertEquals(1, result.getOrderID());
        assertEquals("u1", result.getUserID());
        assertEquals(10, result.getVenueID());
        assertEquals("Gym", result.getVenueName());
        assertEquals(2, result.getState());
        assertEquals(3, result.getHours());
        assertEquals(180, result.getTotal());
        assertEquals(order.getOrderTime(), result.getOrderTime());
        assertEquals(order.getStartTime(), result.getStartTime());
        verify(orderDao).findByOrderID(1);
        verify(venueDao).findByVenueID(10);
    }

    @Test
    void returnVoMapsWholeList() {
        Order order1 = buildOrder(2, "u2", 11, 1, 0, 0);
        Order order2 = buildOrder(3, "u3", 12, 3, 2, 90);
        Venue venue1 = buildVenue(11, "Pool");
        Venue venue2 = buildVenue(12, "Court");
        when(orderDao.findByOrderID(2)).thenReturn(order1);
        when(orderDao.findByOrderID(3)).thenReturn(order2);
        when(venueDao.findByVenueID(11)).thenReturn(venue1);
        when(venueDao.findByVenueID(12)).thenReturn(venue2);

        List<OrderVo> result = orderVoService.returnVo(Arrays.asList(order1, order2));

        assertEquals(2, result.size());
        assertEquals("Pool", result.get(0).getVenueName());
        assertEquals("Court", result.get(1).getVenueName());
        assertEquals(0, result.get(0).getHours());
        assertEquals(90, result.get(1).getTotal());
    }

    @Test
    void returnOrderVoByOrderIdThrowsWhenOrderMissing() {
        when(orderDao.findByOrderID(99)).thenReturn(null);

        assertThrows(NullPointerException.class, () -> orderVoService.returnOrderVoByOrderID(99));
        verify(orderDao).findByOrderID(99);
        verifyNoInteractions(venueDao);
    }

    @Test
    void returnOrderVoByOrderIdThrowsWhenVenueMissing() {
        Order order = buildOrder(100, "u100", 200, 1, 1, 30);
        when(orderDao.findByOrderID(100)).thenReturn(order);
        when(venueDao.findByVenueID(200)).thenReturn(null);

        assertThrows(NullPointerException.class, () -> orderVoService.returnOrderVoByOrderID(100));
        verify(orderDao).findByOrderID(100);
        verify(venueDao).findByVenueID(200);
    }

    @Test
    void returnVoReturnsEmptyListForBoundaryInput() {
        List<OrderVo> result = orderVoService.returnVo(Collections.emptyList());

        assertTrue(result.isEmpty());
        verifyNoInteractions(orderDao, venueDao);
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
        order.setStartTime(LocalDateTime.of(2026, 3, 23, 12, 0));
        return order;
    }

    private static Venue buildVenue(int id, String venueName) {
        Venue venue = new Venue();
        venue.setVenueID(id);
        venue.setVenueName(venueName);
        return venue;
    }
}
