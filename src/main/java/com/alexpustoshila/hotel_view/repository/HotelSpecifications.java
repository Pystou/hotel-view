package com.alexpustoshila.hotel_view.repository;

import com.alexpustoshila.hotel_view.entity.Hotel;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

public class HotelSpecifications {
    public static Specification<Hotel> hasName(String name) {
        return (root, query, cb) -> name == null ? cb.conjunction() :
                cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Hotel> hasBrand(String brand){
        return (root, query, cd) -> brand == null ? cd.conjunction() :
                cd.like(cd.lower(root.get("brand").get("name")), "%" + brand.toLowerCase() + "%");
    }

    public static Specification<Hotel> hasCity(String city){
        return (root, query, cd) -> city == null ? cd.conjunction() :
                cd.like(cd.lower(root.get("address").get("city")), "%" + city.toLowerCase() + "%");
    }

    public static Specification<Hotel> hasCountry(String country){
        return (root, query, cd) -> country == null ? cd.conjunction() :
                cd.like(cd.lower(root.get("address").get("country")), "%" + country.toLowerCase() + "%");
    }

    public static Specification<Hotel> hasAmenity(String amenity){
        return (root, query, cd) -> {
            if(amenity == null)
                return cd.conjunction();

            query.distinct(true);

            Join<Object, Object> amenitiesJoin = root.join("amenities");

            return cd.equal(cd.lower(amenitiesJoin.get("name")), amenity.toLowerCase());
        };

    }
}
