package com.alexpustoshila.hotel_view.service;

import com.alexpustoshila.hotel_view.dto.*;
import com.alexpustoshila.hotel_view.entity.*;
import com.alexpustoshila.hotel_view.repository.AmenityRepository;
import com.alexpustoshila.hotel_view.repository.BrandRepository;
import com.alexpustoshila.hotel_view.repository.HotelRepository;
import com.alexpustoshila.hotel_view.repository.HotelSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final BrandRepository brandRepository;
    private final AmenityRepository amenityRepository;

    public HotelServiceImpl(HotelRepository hotelRepository, BrandRepository brandRepository, AmenityRepository amenityRepository){
        this.hotelRepository = hotelRepository;
        this.brandRepository = brandRepository;
        this.amenityRepository = amenityRepository;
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

    @Override
    @Transactional
    public HotelShortDto createHotel(HotelCreateDto createDto) {
        Brand brand = null;
        if(createDto.getBrand() != null && !createDto.getBrand().isBlank())
            brand = brandRepository.findByName(createDto.getBrand()).orElseGet(() -> brandRepository.save(new Brand(createDto.getBrand())));

        Address address = new Address(
                createDto.getAddress().getHouseNumber(),
                createDto.getAddress().getStreet(),
                createDto.getAddress().getCity(),
                createDto.getAddress().getCountry(),
                createDto.getAddress().getPostCode()
        );

        Contacts contacts = new Contacts(
                createDto.getContacts().getPhone(),
                createDto.getContacts().getEmail()
        );

        ArrivalTime arrivalTime = new ArrivalTime(
                createDto.getArrivalTime().getCheckIn(),
                createDto.getArrivalTime().getCheckOut()
        );

        Hotel hotel = new Hotel(
                createDto.getName(),
                createDto.getDescription(),
                brand,
                address,
                contacts,
                arrivalTime
        );

        Hotel savedHotel = hotelRepository.save(hotel);

        return convertToShortDto(savedHotel);
    }

    @Override
    @Transactional
    public void addAmenitiesToHotel(Long id, List<String> amenities) {
        Hotel hotel = hotelRepository.findById(id).orElseThrow(()->new RuntimeException("Hotel not found with id: " + id));

        for (String amenityName : amenities){
            if (amenityName == null || amenityName.isBlank())
                continue;

            Amenity amenity = amenityRepository.findByName(amenityName).orElseGet(() -> amenityRepository.save(new Amenity(amenityName)));

            hotel.getAmenities().add(amenity);
        }

        hotelRepository.save(hotel);
    }

    @Override
    public Map<String, Long> getHistogramByParam(String param) {
        List<Hotel> hotels = hotelRepository.findAll();

        return switch (param.toLowerCase()) {
            case "brand" -> hotels.stream().filter(hotel -> hotel.getBrand() != null)
                    .collect(Collectors.groupingBy(hotel -> hotel.getBrand().getName(), Collectors.counting()));
            case "city" ->
                    hotels.stream().collect(Collectors.groupingBy(hotel -> hotel.getAddress().getCity(), Collectors.counting()));
            case "country" ->
                    hotels.stream().collect(Collectors.groupingBy(hotel -> hotel.getAddress().getCountry(), Collectors.counting()));
            case "amenities" -> hotels.stream().flatMap(h -> h.getAmenities().stream().map(Amenity::getName))
                    .collect(Collectors.groupingBy(name -> name, Collectors.counting()));
            default -> throw new IllegalArgumentException("Unknown histogram parameter: " + param);
        };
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
