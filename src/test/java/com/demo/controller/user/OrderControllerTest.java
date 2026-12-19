package com.demo.controller.user;

import com.demo.entity.Order;
import com.demo.entity.User;
import com.demo.entity.Venue;
import com.demo.entity.vo.OrderVo;
import com.demo.entity.vo.VenueOrder;
import com.demo.exception.LoginException;
import com.demo.service.OrderService;
import com.demo.service.OrderVoService;
import com.demo.service.VenueService;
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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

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
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @Mock
    private OrderVoService orderVoService;

    @Mock
    private VenueService venueService;

    @InjectMocks
    private OrderController controller;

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
    void orderManageReturnsViewForLoggedInUser() throws Exception {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("orderTime").descending());
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u1"));

        when(orderService.findUserOrder("u1", pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(buildOrder(1, "u1")), pageable, 6));

        mockMvc.perform(get("/order_manage").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("order_manage"))
                .andExpect(model().attribute("total", 2));

        verify(orderService).findUserOrder("u1", pageable);
    }

    @Test
    void orderManageThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(get("/order_manage")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void orderPlaceWithVenueAddsVenueToModel() throws Exception {
        Venue venue = buildVenue(1, "Gym");
        when(venueService.findByVenueID(1)).thenReturn(venue);

        mockMvc.perform(get("/order_place.do").param("venueID", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("order_place"))
                .andExpect(model().attribute("venue", venue));

        verify(venueService).findByVenueID(1);
    }

    @Test
    void orderPlaceReturnsView() throws Exception {
        mockMvc.perform(get("/order_place"))
                .andExpect(status().isOk())
                .andExpect(view().name("order_place"));
    }

    @Test
    void getOrderListReturnsVoJsonForLoggedInUser() throws Exception {
        Pageable pageable = PageRequest.of(1, 5, Sort.by("orderTime").descending());
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u2"));
        Order order = buildOrder(2, "u2");
        OrderVo orderVo = buildOrderVo(2, "u2", "Pool");
        List<Order> orders = Collections.singletonList(order);

        when(orderService.findUserOrder("u2", pageable)).thenReturn(new PageImpl<>(orders, pageable, 1));
        when(orderVoService.returnVo(orders)).thenReturn(Collections.singletonList(orderVo));

        mockMvc.perform(get("/getOrderList.do").param("page", "2").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderID").value(2))
                .andExpect(jsonPath("$[0].venueName").value("Pool"));

        verify(orderService).findUserOrder("u2", pageable);
        verify(orderVoService).returnVo(orders);
    }

    @Test
    void getOrderListThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(get("/getOrderList.do").param("page", "1")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void addOrderSubmitsAndRedirectsForLoggedInUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u3"));

        mockMvc.perform(post("/addOrder.do")
                        .session(session)
                        .param("venueName", "Gym")
                        .param("date", "2026-04-20")
                        .param("startTime", "09:00:00")
                        .param("hours", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("order_manage"));

        verify(orderService).submit("Gym", LocalDateTime.of(2026, 4, 20, 9, 0), 2, "u3");
    }

    @Test
    void addOrderThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(post("/addOrder.do")
                .param("venueName", "Gym")
                .param("date", "2026-04-20")
                .param("startTime", "09:00:00")
                .param("hours", "2")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void finishOrderInvokesServiceForLoggedInUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u3"));

        mockMvc.perform(post("/finishOrder.do").session(session).param("orderID", "11"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(orderService).finishOrder(11);
    }

    @Test
    void finishOrderThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class,
                () -> mockMvc.perform(post("/finishOrder.do").param("orderID", "11")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void modifyOrderPageAddsOrderAndVenueToModel() throws Exception {
        Order order = buildOrder(12, "u4");
        order.setVenueID(4);
        Venue venue = buildVenue(4, "Court");
        when(orderService.findById(12)).thenReturn(order);
        when(venueService.findByVenueID(4)).thenReturn(venue);

        mockMvc.perform(get("/modifyOrder.do").param("orderID", "12"))
                .andExpect(status().isOk())
                .andExpect(view().name("order_edit"))
                .andExpect(model().attribute("order", order))
                .andExpect(model().attribute("venue", venue));

        verify(orderService).findById(12);
        verify(venueService).findByVenueID(4);
    }

    @Test
    void modifyOrderUpdatesAndRedirectsForLoggedInUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u5"));

        mockMvc.perform(post("/modifyOrder")
                        .session(session)
                        .param("venueName", "Gym")
                        .param("date", "2026-04-21")
                        .param("startTime", "10:00:00")
                        .param("hours", "3")
                        .param("orderID", "12"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("order_manage"));

        verify(orderService).updateOrder(12, "Gym", LocalDateTime.of(2026, 4, 21, 10, 0), 3, "u5");
    }

    @Test
    void modifyOrderThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class, () -> mockMvc.perform(post("/modifyOrder")
                .param("venueName", "Gym")
                .param("date", "2026-04-21")
                .param("startTime", "10:00:00")
                .param("hours", "3")
                .param("orderID", "12")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void deleteOrderInvokesServiceAndReturnsTrueForLoggedInUser() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("user", buildUser("u3"));

        mockMvc.perform(post("/delOrder.do").session(session).param("orderID", "13"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(orderService).delOrder(13);
    }

    @Test
    void deleteOrderThrowsWhenUserNotLoggedIn() {
        Exception exception = assertThrows(Exception.class,
                () -> mockMvc.perform(post("/delOrder.do").param("orderID", "13")));
        assertTrue(exception instanceof LoginException || exception.getCause() instanceof LoginException);
    }

    @Test
    void getOrderReturnsVenueOrderJson() throws Exception {
        Venue venue = buildVenue(6, "Badminton");
        Order order = buildOrder(14, "u6");
        order.setVenueID(6);
        when(venueService.findByVenueName("Badminton")).thenReturn(venue);
        when(orderService.findDateOrder(6, LocalDateTime.of(2026, 4, 20, 0, 0), LocalDateTime.of(2026, 4, 21, 0, 0)))
                .thenReturn(Collections.singletonList(order));

        mockMvc.perform(get("/order/getOrderList.do")
                        .param("venueName", "Badminton")
                        .param("date", "2026-04-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.venue.venueID").value(6))
                .andExpect(jsonPath("$.venue.venueName").value("Badminton"))
                .andExpect(jsonPath("$.orders[0].orderID").value(14));

        verify(venueService).findByVenueName("Badminton");
        verify(orderService).findDateOrder(6, LocalDateTime.of(2026, 4, 20, 0, 0), LocalDateTime.of(2026, 4, 21, 0, 0));
    }

    private static User buildUser(String userId) {
        User user = new User();
        user.setUserID(userId);
        return user;
    }

    private static Venue buildVenue(int id, String name) {
        Venue venue = new Venue();
        venue.setVenueID(id);
        venue.setVenueName(name);
        venue.setPrice(100);
        return venue;
    }

    private static Order buildOrder(int id, String userId) {
        Order order = new Order();
        order.setOrderID(id);
        order.setUserID(userId);
        order.setVenueID(1);
        order.setState(1);
        order.setOrderTime(LocalDateTime.of(2026, 3, 22, 10, 0));
        order.setStartTime(LocalDateTime.of(2026, 3, 23, 9, 0));
        order.setHours(2);
        order.setTotal(80);
        return order;
    }

    private static OrderVo buildOrderVo(int id, String userId, String venueName) {
        return new OrderVo(
                id,
                userId,
                1,
                venueName,
                1,
                LocalDateTime.of(2026, 3, 22, 10, 0),
                LocalDateTime.of(2026, 3, 23, 9, 0),
                2,
                80
        );
    }
}
