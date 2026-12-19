package com.demo.service.impl;

import com.demo.dao.VenueDao;
import com.demo.entity.Venue;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VenueServiceImplTest {

    @Mock
    private VenueDao venueDao;

    @InjectMocks
    private VenueServiceImpl venueService;

    @Test
    void findByVenueIdDelegatesToDao() {
        Venue venue = buildVenue(1, "Gym", 80);
        when(venueDao.getOne(1)).thenReturn(venue);

        Venue result = venueService.findByVenueID(1);

        assertSame(venue, result);
        verify(venueDao).getOne(1);
    }

    @Test
    void findByVenueNameDelegatesToDao() {
        Venue venue = buildVenue(2, "Pool", 50);
        when(venueDao.findByVenueName("Pool")).thenReturn(venue);

        Venue result = venueService.findByVenueName("Pool");

        assertSame(venue, result);
        verify(venueDao).findByVenueName("Pool");
    }

    @Test
    void findByVenueNameReturnsNullForUnknownVenue() {
        when(venueDao.findByVenueName("Unknown")).thenReturn(null);

        Venue result = venueService.findByVenueName("Unknown");

        assertNull(result);
        verify(venueDao).findByVenueName("Unknown");
    }

    @Test
    void findAllPageDelegatesToDao() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Venue> page = new PageImpl<>(Collections.singletonList(buildVenue(3, "Hall", 60)), pageable, 1);
        when(venueDao.findAll(pageable)).thenReturn(page);

        Page<Venue> result = venueService.findAll(pageable);

        assertSame(page, result);
        verify(venueDao).findAll(pageable);
    }

    @Test
    void findAllListDelegatesToDao() {
        List<Venue> venues = Arrays.asList(buildVenue(4, "Room A", 30), buildVenue(5, "Room B", 35));
        when(venueDao.findAll()).thenReturn(venues);

        List<Venue> result = venueService.findAll();

        assertSame(venues, result);
        verify(venueDao).findAll();
    }

    @Test
    void createReturnsSavedVenueId() {
        Venue venue = buildVenue(6, "Court", 45);
        when(venueDao.save(venue)).thenReturn(venue);

        int result = venueService.create(venue);

        assertEquals(6, result);
        verify(venueDao).save(venue);
    }

    @Test
    void updateDelegatesToDao() {
        Venue venue = buildVenue(7, "Updated Court", 55);
        when(venueDao.save(venue)).thenReturn(venue);

        venueService.update(venue);

        verify(venueDao).save(venue);
    }

    @Test
    void deleteByIdDelegatesToDao() {
        venueService.delById(8);

        verify(venueDao).deleteById(8);
    }

    @Test
    void countVenueNameReturnsZeroAtBoundary() {
        when(venueDao.countByVenueName("missing")).thenReturn(0);

        int result = venueService.countVenueName("missing");

        assertEquals(0, result);
        verify(venueDao).countByVenueName("missing");
    }

    @Test
    void countVenueNameReturnsNonZeroForExistingName() {
        when(venueDao.countByVenueName("Gym")).thenReturn(2);

        int result = venueService.countVenueName("Gym");

        assertEquals(2, result);
        verify(venueDao).countByVenueName("Gym");
    }

    private static Venue buildVenue(int id, String name, int price) {
        Venue venue = new Venue();
        venue.setVenueID(id);
        venue.setVenueName(name);
        venue.setDescription(name + "-desc");
        venue.setPrice(price);
        venue.setAddress("addr-" + id);
        venue.setPicture("pic-" + id + ".png");
        venue.setOpen_time("08:00");
        venue.setClose_time("22:00");
        return venue;
    }
}
