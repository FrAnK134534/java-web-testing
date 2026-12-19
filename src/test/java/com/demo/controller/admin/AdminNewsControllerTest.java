package com.demo.controller.admin;

import com.demo.entity.News;
import com.demo.service.NewsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
class AdminNewsControllerTest {

    @Mock
    private NewsService newsService;

    @InjectMocks
    private AdminNewsController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void newsManageReturnsViewAndTotalPages() throws Exception {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("time").ascending());
        News news = buildNews(1, "Spring Boot");

        when(newsService.findAll(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(news), pageable, 21));

        mockMvc.perform(get("/news_manage"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/news_manage"))
                .andExpect(model().attribute("total", 3));

        verify(newsService).findAll(pageable);
    }

    @Test
    void newsAddReturnsView() throws Exception {
        mockMvc.perform(get("/news_add"))
                .andExpect(status().isOk())
                .andExpect(view().name("/admin/news_add"));
    }

    @Test
    void newsEditAddsNewsToModel() throws Exception {
        News news = buildNews(4, "Testing");
        when(newsService.findById(4)).thenReturn(news);

        mockMvc.perform(get("/news_edit").param("newsID", "4"))
                .andExpect(status().isOk())
                .andExpect(view().name("/admin/news_edit"))
                .andExpect(model().attribute("news", news));

        verify(newsService).findById(4);
    }

    @Test
    void newsListReturnsJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 10, Sort.by("time").descending());
        News news = buildNews(5, "Controller Testing");

        when(newsService.findAll(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(news), pageable, 1));

        mockMvc.perform(get("/newsList.do").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].newsID").value(5))
                .andExpect(jsonPath("$[0].title").value("Controller Testing"));

        verify(newsService).findAll(pageable);
    }

    @Test
    void deleteNewsInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(post("/delNews.do").param("newsID", "5"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(newsService).delById(5);
    }

    @Test
    void modifyNewsUpdatesEntityAndRedirects() throws Exception {
        News news = buildNews(6, "Old Title");
        when(newsService.findById(6)).thenReturn(news);

        mockMvc.perform(post("/modifyNews.do")
                        .param("newsID", "6")
                        .param("title", "New Title")
                        .param("content", "New Content"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("news_manage"));

        assertEquals("New Title", news.getTitle());
        assertEquals("New Content", news.getContent());
        assertNotNull(news.getTime());
        verify(newsService).findById(6);
        verify(newsService).update(news);
    }

    @Test
    void addNewsCreatesEntityAndRedirects() throws Exception {
        mockMvc.perform(post("/addNews.do")
                        .param("title", "Fresh News")
                        .param("content", "Hello World"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("news_manage"));

        ArgumentCaptor<News> newsCaptor = ArgumentCaptor.forClass(News.class);
        verify(newsService).create(newsCaptor.capture());
        News createdNews = newsCaptor.getValue();
        assertEquals("Fresh News", createdNews.getTitle());
        assertEquals("Hello World", createdNews.getContent());
        assertNotNull(createdNews.getTime());
    }

    private static News buildNews(int id, String title) {
        News news = new News();
        news.setNewsID(id);
        news.setTitle(title);
        news.setContent("Content");
        news.setTime(LocalDateTime.of(2026, 3, 20, 9, 0));
        return news;
    }
}
