package com.example.exploresligojpa.repo;

import com.example.exploresligojpa.entity.Tour;
import com.example.exploresligojpa.entity.TourPackage;
import com.example.exploresligojpa.enums.Difficulty;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourRepository extends JpaRepository<Tour, Long> {

  List<Tour> findByDifficulty(Difficulty difficulty);

  List<Tour> findByTourPackageCode(String code);
}
