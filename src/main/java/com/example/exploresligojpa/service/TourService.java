package com.example.exploresligojpa.service;

import com.example.exploresligojpa.entity.Tour;
import com.example.exploresligojpa.entity.TourPackage;
import com.example.exploresligojpa.enums.Difficulty;
import com.example.exploresligojpa.repo.TourPackageRepository;
import com.example.exploresligojpa.repo.TourRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TourService {

  private final TourRepository tourRepository;
  private final TourPackageRepository tourPackageRepository;

  public List<Tour> getAllTours() {
    return tourRepository.findAll();
  }

  public Optional<Tour> getTourById(Long id) {
    return tourRepository.findById(id);
  }

  public List<Tour> getToursByDifficulty(Difficulty difficulty) {
    return tourRepository.findByDifficulty(difficulty);
  }

  public List<Tour> getToursByTourPackage(String code) {
    return tourRepository.findByTourPackageCode(code);
  }

  @Transactional
  public Tour createTour(String packageCode, Tour tour) {

    TourPackage tourPackage = tourPackageRepository.findById(packageCode)
        .orElseThrow(() -> new EntityNotFoundException(
            "Tour package not found with code: " + packageCode));

    tourPackage.addTour(tour);

    return tourRepository.save(tour);
  }

  @Transactional
  public Tour updateTour(Long id, Tour updatedTour) {

    Tour existingTour = tourRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException(
            "Tour not found with id: " + id));

    existingTour.setTitle(updatedTour.getTitle());
    existingTour.setDescription(updatedTour.getDescription());
    existingTour.setPrice(updatedTour.getPrice());
    existingTour.setDuration(updatedTour.getDuration());
    existingTour.setRegion(updatedTour.getRegion());
    existingTour.setDifficulty(updatedTour.getDifficulty());

    return tourRepository.save(existingTour);
  }

  @Transactional
  public void deleteTour(Long id) {

    if (!tourRepository.existsById(id)) {
      throw new EntityNotFoundException(
          "Tour not found with id: " + id);
    }

    tourRepository.deleteById(id);
  }

  @Transactional
  public void removeTourFromPackage(String packageCode, Long tourId) {

    TourPackage tourPackage = tourPackageRepository.findById(packageCode)
        .orElseThrow(() -> new EntityNotFoundException(
            "Tour package not found with code: " + packageCode));

    Tour tour = tourRepository.findById(tourId)
        .orElseThrow(() -> new EntityNotFoundException(
            "Tour not found with id: " + tourId));

    if (tour.getTourPackage() == null ||
        !tour.getTourPackage().getCode().equals(packageCode)) {
      throw new IllegalArgumentException(
          "Tour does not belong to package: " + packageCode);
    }

    tourPackage.removeTour(tour);
  }
}
