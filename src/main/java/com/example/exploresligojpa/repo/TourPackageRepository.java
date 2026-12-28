package com.example.exploresligojpa.repo;

import com.example.exploresligojpa.entity.TourPackage;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourPackageRepository extends JpaRepository<TourPackage, String> {
}
