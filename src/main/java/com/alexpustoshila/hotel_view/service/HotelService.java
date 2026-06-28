package com.alexpustoshila.hotel_view.service;

import com.alexpustoshila.hotel_view.dto.HotelCreateDto;
import com.alexpustoshila.hotel_view.dto.HotelDetailsDto;
import com.alexpustoshila.hotel_view.dto.HotelShortDto;

import java.util.List;

public interface HotelService {
    List<HotelShortDto> getAllHotelShortInfo();
    HotelDetailsDto getHotelDetailsById(Long id);

    List<HotelShortDto> searchHotels(String name, String brand, String city, String country, String amenity);

    HotelShortDto createHotel(HotelCreateDto createDto);

    void addAmenitiesToHotel(Long id, List<String> amenities);
}
