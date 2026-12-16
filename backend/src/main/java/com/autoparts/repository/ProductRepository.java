package com.autoparts.repository;

import com.autoparts.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByFeaturedTrueOrderByName();

    /** All products that fit at least one of the given vehicles. */
    @Query("SELECT DISTINCT p FROM Product p JOIN p.compatibleVehicles v "
            + "WHERE v.id IN :vehicleIds ORDER BY p.name")
    List<Product> findCompatible(@Param("vehicleIds") Collection<Long> vehicleIds);
}
