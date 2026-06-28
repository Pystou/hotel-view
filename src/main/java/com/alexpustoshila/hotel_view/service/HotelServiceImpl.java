package com.alexpustoshila.hotel_view.service;

import com.alexpustoshila.hotel_view.dto.*;
import com.alexpustoshila.hotel_view.entity.Amenity;
import com.alexpustoshila.hotel_view.entity.Hotel;
import com.alexpustoshila.hotel_view.repository.HotelRepository;
import com.alexpustoshila.hotel_view.repository.HotelSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;

    public HotelServiceImpl(HotelRepository hotelRepository){
        this.hotelRepository = hotelRepository;
    }

    @Override
    public List<HotelShortDto> getAllHotelShortInfo() {
        List<Hotel> hotels = hotelRepository.findAll();

        return hotels.stream().map(this::convertToShortDto).toList();
    }

    @Override
    public HotelDetailsDto getHotelDetailsById(Long id) {
        Hotel hotel = hotelRepository.findById(id).orElseThrow(()-> new RuntimeException("Hotel not found with id: " + id));

        return convertToDetailsDto(hotel);
    }

    @Override
    public List<HotelShortDto> searchHotels(String name, String brand, String city, String country, String amenity) {
        Specification<Hotel> hotelSpecification = Specification.where(HotelSpecifications.hasName(name))
                .and(HotelSpecifications.hasBrand(brand))
                .and(HotelSpecifications.hasCity(city))
                .and(HotelSpecifications.hasCountry(country))
                .and(HotelSpecifications.hasAmenity(amenity));

        List<Hotel> filteredHotels = hotelRepository.findAll(hotelSpecification);

        return filteredHotels.stream().map(this::convertToShortDto).toList();
    }

    private HotelDetailsDto convertToDetailsDto(Hotel hotel){
        AddressDto addressDto = new AddressDto(
                hotel.getAddress().getHouseNumber(),
                hotel.getAddress().getStreet(),
                hotel.getAddress().getCity(),
                hotel.getAddress().getCountry(),
                hotel.getAddress().getPostCode()
        );

        ContactsDto contactsDto = new ContactsDto(
                hotel.getContacts().getPhone(),
                hotel.getContacts().getEmail()
        );

        ArrivalTimeDto arrivalTimeDto = new ArrivalTimeDto(
                hotel.getArrivalTime().getCheckIn(),
                hotel.getArrivalTime().getCheckOut()
        );

        List<String> amenityNames = hotel.getAmenities().stream().map(Amenity::getName).toList();

        String brandName = (hotel.getBrand() != null) ? hotel.getBrand().getName() : null;

        return new HotelDetailsDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                brandName,
                addressDto,
                contactsDto,
                arrivalTimeDto,
                amenityNames
        );
    }

    private HotelShortDto convertToShortDto(Hotel hotel) {
        String fullAddress = String.format("%d %s, %s, %s, %s",
                hotel.getAddress().getHouseNumber(),
                hotel.getAddress().getStreet(),
                hotel.getAddress().getCity(),
                hotel.getAddress().getPostCode(),
                hotel.getAddress().getCountry()
        );

        return new HotelShortDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                fullAddress,
                hotel.getContacts().getPhone()
        );
    }
}
