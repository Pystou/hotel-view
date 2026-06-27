package com.alexpustoshila.hotel_view.repository;

import com.alexpustoshila.hotel_view.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
}
