package com.example.exploresligojpa.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tour_package")
@Getter
@Setter
@NoArgsConstructor
public class TourPackage {

  @Id
  @Column(nullable = false, unique = true, length = 20)
  private String code;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(length = 1000)
  private String description;

  @OneToMany(
      mappedBy = "tourPackage",
      cascade = CascadeType.ALL
  )
  private List<Tour> tours = new ArrayList<>();

  // Add a tour and maintain both sides of the relationship
  public void addTour(Tour tour) {
    tours.add(tour);
    tour.setTourPackage(this);
  }

  // Remove a tour and maintain both sides of the relationship
  public void removeTour(Tour tour) {
    tours.remove(tour);
    tour.setTourPackage(null);
  }
}
