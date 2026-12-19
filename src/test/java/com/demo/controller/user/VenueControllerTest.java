package com.demo.controller.user;

import com.demo.entity.Venue;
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
class VenueControllerTest {

    @Mock
    private VenueService venueService;

    @InjectMocks
    private VenueController controller;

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
    void venueAddsVenueToModel() throws Exception {
        Venue venue = buildVenue(3, "Gym");
        when(venueService.findByVenueID(3)).thenReturn(venue);

        mockMvc.perform(get("/venue").param("venueID", "3"))
                .andExpect(status().isOk())
                .andExpect(view().name("venue"))
                .andExpect(model().attribute("venue", venue));

        verify(venueService).findByVenueID(3);
    }

    @Test
    void getVenueListReturnsPageJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 5, Sort.by("venueID").ascending());
        Venue venue = buildVenue(4, "Pool");
        when(venueService.findAll(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(venue), pageable, 1));

        mockMvc.perform(get("/venuelist/getVenueList").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].venueID").value(4))
                .andExpect(jsonPath("$.content[0].venueName").value("Pool"));

        verify(venueService).findAll(pageable);
    }

    @Test
    void venueListReturnsViewAndModel() throws Exception {
        Pageable pageable = PageRequest.of(0, 5, Sort.by("venueID").ascending());
        Venue venue = buildVenue(5, "Court");
        List<Venue> venues = Collections.singletonList(venue);
        when(venueService.findAll(pageable)).thenReturn(new PageImpl<>(venues, pageable, 6));

        mockMvc.perform(get("/venue_list"))
                .andExpect(status().isOk())
                .andExpect(view().name("venue_list"))
                .andExpect(model().attribute("venue_list", venues))
                .andExpect(model().attribute("total", 2));

        verify(venueService, times(2)).findAll(pageable);
    }

    private static Venue buildVenue(int id, String name) {
        Venue venue = new Venue();
        venue.setVenueID(id);
        venue.setVenueName(name);
        venue.setPrice(80);
        venue.setAddress("Address");
        return venue;
    }
}
