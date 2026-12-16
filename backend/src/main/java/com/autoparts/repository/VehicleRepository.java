package com.autoparts.repository;

import com.autoparts.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByMake(String make);

    List<Vehicle> findByMakeAndModel(String make, String model);

    List<Vehicle> findByMakeAndModelAndModelYear(String make, String model, Integer modelYear);

    @Query("SELECT DISTINCT v.make FROM Vehicle v ORDER BY v.make")
    List<String> findAllMakes();

    @Query("SELECT DISTINCT v.model FROM Vehicle v WHERE v.make = :make ORDER BY v.model")
    List<String> findModelsByMake(@Param("make") String make);

    @Query("SELECT DISTINCT v.modelYear FROM Vehicle v WHERE v.make = :make AND v.model = :model "
            + "ORDER BY v.modelYear DESC")
    List<Integer> findYears(@Param("make") String make, @Param("model") String model);
}
