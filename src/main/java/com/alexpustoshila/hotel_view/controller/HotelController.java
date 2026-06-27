package com.alexpustoshila.hotel_view.controller;

import com.alexpustoshila.hotel_view.dto.HotelDetailsDto;
import com.alexpustoshila.hotel_view.dto.HotelShortDto;
import com.alexpustoshila.hotel_view.service.HotelService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/property-view")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @GetMapping("/hotels")
    public List<HotelShortDto> getAllHotels(){
        return hotelService.getAllHotelShortInfo();
    }

    @GetMapping("/hotels/{id}")
    public HotelDetailsDto getHotelById(@PathVariable Long id){
        return hotelService.getHotelDetailsById(id);
    }
}
