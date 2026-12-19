package com.demo.controller.admin;

import com.demo.entity.Venue;
import com.demo.service.VenueService;
import com.demo.utils.FileUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class AdminVenueControllerTest {

    @Mock
    private VenueService venueService;

    @InjectMocks
    private AdminVenueController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void venueManageReturnsViewAndTotalPages() throws Exception {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("venueID").ascending());
        Venue venue = buildVenue(1, "Gym");

        when(venueService.findAll(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(venue), pageable, 21));

        mockMvc.perform(get("/venue_manage"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/venue_manage"))
                .andExpect(model().attribute("total", 3));

        verify(venueService).findAll(pageable);
    }

    @Test
    void editVenueAddsVenueToModel() throws Exception {
        Venue venue = buildVenue(2, "Pool");
        when(venueService.findByVenueID(2)).thenReturn(venue);

        mockMvc.perform(get("/venue_edit").param("venueID", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("/admin/venue_edit"))
                .andExpect(model().attribute("venue", venue));

        verify(venueService).findByVenueID(2);
    }

    @Test
    void venueAddReturnsView() throws Exception {
        mockMvc.perform(get("/venue_add"))
                .andExpect(status().isOk())
                .andExpect(view().name("/admin/venue_add"));
    }

    @Test
    void getVenueListReturnsJson() throws Exception {
        Pageable pageable = PageRequest.of(1, 10, Sort.by("venueID").ascending());
        Venue venue = buildVenue(3, "Court");

        when(venueService.findAll(pageable))
                .thenReturn(new PageImpl<>(Collections.singletonList(venue), pageable, 1));

        mockMvc.perform(get("/venueList.do").param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].venueID").value(3))
                .andExpect(jsonPath("$[0].venueName").value("Court"));

        verify(venueService).findAll(pageable);
    }

    @Test
    void addVenueWithEmptyPictureCreatesVenueAndRedirects() throws Exception {
        MockMultipartFile emptyPicture =
                new MockMultipartFile("picture", "", "application/octet-stream", new byte[0]);
        when(venueService.create(org.mockito.ArgumentMatchers.any(Venue.class))).thenReturn(10);

        mockMvc.perform(multipart("/addVenue.do")
                        .file(emptyPicture)
                        .param("venueName", "Gym")
                        .param("address", "Building A")
                        .param("description", "Indoor")
                        .param("price", "80")
                        .param("open_time", "08:00")
                        .param("close_time", "22:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("venue_manage"));

        ArgumentCaptor<Venue> venueCaptor = ArgumentCaptor.forClass(Venue.class);
        verify(venueService).create(venueCaptor.capture());
        Venue createdVenue = venueCaptor.getValue();
        assertEquals("Gym", createdVenue.getVenueName());
        assertEquals("Building A", createdVenue.getAddress());
        assertEquals("Indoor", createdVenue.getDescription());
        assertEquals(80, createdVenue.getPrice());
        assertEquals("", createdVenue.getPicture());
    }

    @Test
    void addVenueRedirectsToAddPageWhenCreateFails() throws Exception {
        MockMultipartFile emptyPicture =
                new MockMultipartFile("picture", "", "application/octet-stream", new byte[0]);
        when(venueService.create(org.mockito.ArgumentMatchers.any(Venue.class))).thenReturn(0);

        mockMvc.perform(multipart("/addVenue.do")
                        .file(emptyPicture)
                        .param("venueName", "FailVenue")
                        .param("address", "Building B")
                        .param("description", "Fail case")
                        .param("price", "50")
                        .param("open_time", "09:00")
                        .param("close_time", "20:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("venue_add"));
    }

    @Test
    void modifyVenueWithEmptyPictureKeepsOriginalPictureAndRedirects() throws Exception {
        MockMultipartFile emptyPicture =
                new MockMultipartFile("picture", "", "application/octet-stream", new byte[0]);
        Venue venue = buildVenue(4, "Old Gym");
        venue.setPicture("old.png");
        when(venueService.findByVenueID(4)).thenReturn(venue);

        mockMvc.perform(multipart("/modifyVenue.do")
                        .file(emptyPicture)
                        .param("venueID", "4")
                        .param("venueName", "New Gym")
                        .param("address", "Building C")
                        .param("description", "Updated")
                        .param("price", "90")
                        .param("open_time", "07:00")
                        .param("close_time", "23:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("venue_manage"));

        assertEquals("New Gym", venue.getVenueName());
        assertEquals("Building C", venue.getAddress());
        assertEquals("Updated", venue.getDescription());
        assertEquals(90, venue.getPrice());
        assertEquals("old.png", venue.getPicture());
        verify(venueService).findByVenueID(4);
        verify(venueService).update(venue);
    }

    @Test
    void deleteVenueInvokesServiceAndReturnsTrue() throws Exception {
        mockMvc.perform(post("/delVenue.do").param("venueID", "8"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(venueService).delById(8);
    }

    @Test
    void checkVenueNameReturnsTrueWhenAvailable() throws Exception {
        when(venueService.countVenueName("NewVenue")).thenReturn(0);

        mockMvc.perform(post("/checkVenueName.do").param("venueName", "NewVenue"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(venueService).countVenueName("NewVenue");
    }

    @Test
    void checkVenueNameReturnsFalseWhenDuplicate() throws Exception {
        when(venueService.countVenueName("ExistsVenue")).thenReturn(1);

        mockMvc.perform(post("/checkVenueName.do").param("venueName", "ExistsVenue"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        verify(venueService).countVenueName("ExistsVenue");
    }

    @Test
    void addVenueWithPictureCreatesPicturePath() throws Exception {
        MockMultipartFile picture =
                new MockMultipartFile("picture", "gym.png", "image/png", "img".getBytes());
        when(venueService.create(org.mockito.ArgumentMatchers.any(Venue.class))).thenReturn(11);

        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.saveVenueFile(any())).thenReturn("file/venue/mock-gym.png");

            mockMvc.perform(multipart("/addVenue.do")
                            .file(picture)
                            .param("venueName", "Photo Gym")
                            .param("address", "Building D")
                            .param("description", "Has photo")
                            .param("price", "100")
                            .param("open_time", "08:30")
                            .param("close_time", "21:30"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("venue_manage"));
        }

        ArgumentCaptor<Venue> venueCaptor = ArgumentCaptor.forClass(Venue.class);
        verify(venueService).create(venueCaptor.capture());
        assertEquals("file/venue/mock-gym.png", venueCaptor.getValue().getPicture());
    }

    @Test
    void modifyVenueWithPictureUpdatesPicturePath() throws Exception {
        MockMultipartFile picture =
                new MockMultipartFile("picture", "new.png", "image/png", "img".getBytes());
        Venue venue = buildVenue(5, "Photo Old");
        venue.setPicture("old.png");
        when(venueService.findByVenueID(5)).thenReturn(venue);

        try (MockedStatic<FileUtil> fileUtilMock = mockStatic(FileUtil.class)) {
            fileUtilMock.when(() -> FileUtil.saveVenueFile(any())).thenReturn("file/venue/mock-new.png");

            mockMvc.perform(multipart("/modifyVenue.do")
                            .file(picture)
                            .param("venueID", "5")
                            .param("venueName", "Photo New")
                            .param("address", "Building E")
                            .param("description", "New photo")
                            .param("price", "120")
                            .param("open_time", "06:00")
                            .param("close_time", "22:30"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("venue_manage"));
        }

        assertEquals("Photo New", venue.getVenueName());
        assertEquals("file/venue/mock-new.png", venue.getPicture());
        verify(venueService).findByVenueID(5);
        verify(venueService).update(venue);
    }

    private static Venue buildVenue(int id, String name) {
        Venue venue = new Venue();
        venue.setVenueID(id);
        venue.setVenueName(name);
        venue.setDescription("Description");
        venue.setPrice(60);
        venue.setPicture("");
        venue.setAddress("Address");
        venue.setOpen_time("08:00");
        venue.setClose_time("22:00");
        return venue;
    }
}
