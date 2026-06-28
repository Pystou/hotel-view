package com.alexpustoshila.hotel_view.controller;

import com.alexpustoshila.hotel_view.dto.HotelCreateDto;
import com.alexpustoshila.hotel_view.dto.HotelDetailsDto;
import com.alexpustoshila.hotel_view.dto.HotelShortDto;
import com.alexpustoshila.hotel_view.service.HotelService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping("/search")
    public List<HotelShortDto> searchHotels(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String amenities) {

        return hotelService.searchHotels(name, brand, city, country, amenities);
    }

    @PostMapping("/hotels")
    @ResponseStatus(HttpStatus.CREATED)
    public HotelShortDto createHotel(@RequestBody HotelCreateDto createDto) {
        return hotelService.createHotel(createDto);
    }

    @PostMapping("/hotels/{id}/amenities")
    public void addAmenitiesToHotel(@PathVariable Long id, @RequestBody List<String> amenities){
        hotelService.addAmenitiesToHotel(id, amenities);
    }

    @GetMapping("/histogram/{param}")
    public java.util.Map<String, Long> getHistogram(@PathVariable String param) {
        return hotelService.getHistogramByParam(param);
    }
}
