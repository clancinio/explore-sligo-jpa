package com.example.exploresligojpa.service;

import com.example.exploresligojpa.entity.TourPackage;
import com.example.exploresligojpa.repo.TourPackageRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TourPackageService {

  private final TourPackageRepository tourPackageRepository;

  public List<TourPackage> getAllTourPackages() {
    return tourPackageRepository.findAll();
  }

  public Optional<TourPackage> getTourPackageByCode(String code) {
    return tourPackageRepository.findById(code);
  }

  @Transactional public TourPackage createTourPackage(String code, TourPackage tourPackage) {
    if (tourPackageRepository.existsById(code)) {
      throw new IllegalArgumentException(
          "Tour package already exists with code: " + code);
    }

    tourPackage.setCode(code);
    return tourPackageRepository.save(tourPackage);
  }

  @Transactional
  public TourPackage updateTourPackage(
      String code, TourPackage updatedTourPackage) {

    TourPackage existingTourPackage =
        tourPackageRepository.findById(code)
            .orElseThrow(() -> new EntityNotFoundException(
                "Tour package not found with code: " + code));

    existingTourPackage.setName(updatedTourPackage.getName());
    existingTourPackage.setDescription(updatedTourPackage.getDescription());

    return tourPackageRepository.save(existingTourPackage);
  }

  @Transactional
  public void deleteTourPackage(String code) {

    if (!tourPackageRepository.existsById(code)) {
      throw new EntityNotFoundException(
          "Tour package not found with code: " + code);
    }

    tourPackageRepository.deleteById(code);
  }
}
