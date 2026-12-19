package com.demo.controller.admin;

import com.demo.entity.Order;
import com.demo.entity.vo.OrderVo;
import com.demo.service.OrderService;
import com.demo.service.OrderVoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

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
class AdminOrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private OrderVoService orderVoService;

    @InjectMocks
    private AdminOrderController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void reservationManageAddsOrderListAndTotalToModel() throws Exception {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("orderTime").descending());
        Order order = buildOrder(1, "u1", 2);
        OrderVo orderVo = buildOrderVo(1, "u1", "Gym", 2);
        List<Order> orders = Collections.singletonList(order);
        List<OrderVo> orderVos = Collections.singletonList(orderVo);

        when(orderService.findAuditOrder()).thenReturn(orders);
        when(orderVoService.returnVo(orders)).thenReturn(orderVos);
        when(orderService.findNoAuditOrder(pageable)).thenReturn(new PageImpl<>(Collections.emptyList(), pageable, 21));

        mockMvc.perform(get("/reservation_manage"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/reservation_manage"))
                .andExpect(model().attribute("order_list", orderVos))
                .andExpect(model().attribute("total", 3));

        verify(orderService).findAuditOrder();
        verify(orderVoService).returnVo(orders);
        verify(orderService).findNoAuditOrder(pageable);
    }

    @Test
    void getNoAuditOrderReturnsVoJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 10, Sort.by("orderTime").descending());
        Order order = buildOrder(2, "u2", 1);
        OrderVo orderVo = buildOrderVo(2, "u2", "Pool", 1);

        when(orderService.findNoAuditOrder(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(order), pageable, 1));
        when(orderVoService.returnVo(Collections.singletonList(order)))
                .thenReturn(Collections.singletonList(orderVo));

        mockMvc.perform(get("/admin/getOrderList.do").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderID").value(2))
                .andExpect(jsonPath("$[0].venueName").value("Pool"))
                .andExpect(jsonPath("$[0].state").value(1));

        verify(orderService).findNoAuditOrder(pageable);
        verify(orderVoService).returnVo(Collections.singletonList(order));
    }

    @Test
    void confirmOrderInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(post("/passOrder.do").param("orderID", "7"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(orderService).confirmOrder(7);
    }

    @Test
    void rejectOrderInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(post("/rejectOrder.do").param("orderID", "8"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(orderService).rejectOrder(8);
    }

    private static Order buildOrder(int id, String userId, int state) {
        Order order = new Order();
        order.setOrderID(id);
        order.setUserID(userId);
        order.setVenueID(1);
        order.setState(state);
        order.setOrderTime(LocalDateTime.of(2026, 3, 22, 10, 0));
        order.setStartTime(LocalDateTime.of(2026, 3, 23, 9, 0));
        order.setHours(2);
        order.setTotal(80);
        return order;
    }

    private static OrderVo buildOrderVo(int id, String userId, String venueName, int state) {
        return new OrderVo(
                id,
                userId,
                1,
                venueName,
                state,
                LocalDateTime.of(2026, 3, 22, 10, 0),
                LocalDateTime.of(2026, 3, 23, 9, 0),
                2,
                80
        );
    }
}
