package com.example.exploresligojpa.config;

import com.example.exploresligojpa.entity.Tour;
import com.example.exploresligojpa.entity.TourPackage;
import com.example.exploresligojpa.repo.TourPackageRepository;
import com.example.exploresligojpa.repo.TourRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

  private final TourRepository tourRepository;
  private final TourPackageRepository tourPackageRepository;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional
  public void run(String... args) throws Exception {

    log.info("Starting Explore Sligo data initialisation...");

    if (tourPackageRepository.count() > 0) {
      log.info("Sample data already exists. Skipping initialisation.");
      return;
    }

    // Load tour packages directly into entities
    List<TourPackage> packages = objectMapper.readValue(
        new ClassPathResource("data/tour-packages.json").getInputStream(),
        objectMapper.getTypeFactory()
            .constructCollectionType(List.class, TourPackage.class)
    );

    tourPackageRepository.saveAll(packages);

    log.info("Successfully loaded {} tour packages.", packages.size());

    // Create package lookup map
    Map<String, TourPackage> packagesByCode = new HashMap<>();

    for (TourPackage tourPackage : packages) {
      packagesByCode.put(tourPackage.getCode(), tourPackage);
    }

    // Read tours as JSON nodes so we can extract packageCode
    JsonNode toursJson = objectMapper.readTree(
        new ClassPathResource("data/tours.json").getInputStream()
    );

    List<Tour> tours = new ArrayList<>();

    for (JsonNode node : toursJson) {

      String packageCode = node.get("packageCode").asText();

      TourPackage tourPackage = packagesByCode.get(packageCode);

      if (tourPackage == null) {
        throw new IllegalStateException(
            "Tour package not found: " + packageCode
        );
      }

      // Convert JSON directly into Tour entity
      Tour tour = objectMapper.treeToValue(node, Tour.class);

      // Associate tour with package
      tourPackage.addTour(tour);

      tours.add(tour);
    }

    tourRepository.saveAll(tours);

    log.info("Successfully loaded {} tours.", tours.size());
    log.info("Explore Sligo data initialisation completed successfully!");
  }
}