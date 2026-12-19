package com.demo.controller;

import com.demo.entity.Message;
import com.demo.entity.News;
import com.demo.entity.Venue;
import com.demo.entity.vo.MessageVo;
import com.demo.service.MessageService;
import com.demo.service.MessageVoService;
import com.demo.service.NewsService;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class IndexControllerTest {

    @Mock
    private NewsService newsService;

    @Mock
    private VenueService venueService;

    @Mock
    private MessageVoService messageVoService;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private IndexController controller;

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
    void indexAddsHomepageDataToModel() throws Exception {
        Pageable venuePageable = PageRequest.of(0, 5, Sort.by("venueID").ascending());
        Pageable newsPageable = PageRequest.of(0, 5, Sort.by("time").descending());
        Pageable messagePageable = PageRequest.of(0, 5, Sort.by("time").descending());

        Venue venue = buildVenue(1, "Gym");
        News news = buildNews(1, "Spring");
        Message message = buildMessage(1, "u1", "hello");
        MessageVo messageVo = buildMessageVo(1, "u1", "hello");
        List<Venue> venues = Collections.singletonList(venue);
        List<News> newsList = Collections.singletonList(news);
        List<Message> messages = Collections.singletonList(message);
        List<MessageVo> messageVos = Collections.singletonList(messageVo);

        when(venueService.findAll(venuePageable)).thenReturn(new PageImpl<>(venues, venuePageable, 1));
        when(newsService.findAll(newsPageable)).thenReturn(new PageImpl<>(newsList, newsPageable, 1));
        when(messageService.findPassState(messagePageable)).thenReturn(new PageImpl<>(messages, messagePageable, 1));
        when(messageVoService.returnVo(messages)).thenReturn(messageVos);

        mockMvc.perform(get("/index"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("user", nullValue()))
                .andExpect(model().attribute("news_list", newsList))
                .andExpect(model().attribute("venue_list", venues))
                .andExpect(model().attribute("message_list", messageVos));

        verify(venueService).findAll(venuePageable);
        verify(newsService).findAll(newsPageable);
        verify(messageService).findPassState(messagePageable);
        verify(messageVoService).returnVo(messages);
    }

    @Test
    void adminIndexReturnsView() throws Exception {
        mockMvc.perform(get("/admin_index"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/admin_index"));
    }

    private static Venue buildVenue(int id, String name) {
        Venue venue = new Venue();
        venue.setVenueID(id);
        venue.setVenueName(name);
        venue.setPrice(80);
        return venue;
    }

    private static News buildNews(int id, String title) {
        News news = new News();
        news.setNewsID(id);
        news.setTitle(title);
        news.setContent("content");
        news.setTime(LocalDateTime.of(2026, 3, 20, 9, 0));
        return news;
    }

    private static Message buildMessage(int id, String userId, String content) {
        Message message = new Message();
        message.setMessageID(id);
        message.setUserID(userId);
        message.setContent(content);
        message.setTime(LocalDateTime.of(2026, 3, 20, 10, 0));
        message.setState(2);
        return message;
    }

    private static MessageVo buildMessageVo(int id, String userId, String content) {
        return new MessageVo(id, userId, content, LocalDateTime.of(2026, 3, 20, 10, 0), "Alice", "avatar.png", 2);
    }
}
