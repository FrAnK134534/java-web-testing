package com.demo.controller.user;

import com.demo.entity.News;
import com.demo.service.NewsService;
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

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class NewsControllerTest {

    @Mock
    private NewsService newsService;

    @InjectMocks
    private NewsController controller;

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
    void newsAddsNewsToModel() throws Exception {
        News news = buildNews(2, "Testing");
        when(newsService.findById(2)).thenReturn(news);

        mockMvc.perform(get("/news").param("newsID", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("news"))
                .andExpect(model().attribute("news", news));

        verify(newsService).findById(2);
    }

    @Test
    void getNewsListReturnsPageJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 5, Sort.by("time").descending());
        News news = buildNews(3, "MockMvc");

        when(newsService.findAll(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(news), pageable, 1));

        mockMvc.perform(get("/news/getNewsList").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].newsID").value(3))
                .andExpect(jsonPath("$.content[0].title").value("MockMvc"));

        verify(newsService).findAll(pageable);
    }

    @Test
    void newsListReturnsViewAndModel() throws Exception {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("time").descending());
        News news = buildNews(4, "Spring Boot");
        List<News> newsList = Collections.singletonList(news);
        when(newsService.findAll(pageable)).thenReturn(new PageImpl<>(newsList, pageable, 6));

        mockMvc.perform(get("/news_list"))
                .andExpect(status().isOk())
                .andExpect(view().name("news_list"))
                .andExpect(model().attribute("news_list", newsList))
                .andExpect(model().attribute("total", 2));

        verify(newsService, times(2)).findAll(pageable);
    }

    private static News buildNews(int id, String title) {
        News news = new News();
        news.setNewsID(id);
        news.setTitle(title);
        news.setContent("content");
        news.setTime(LocalDateTime.of(2026, 3, 20, 9, 0));
        return news;
    }
}
