package com.autoparts.service;

import com.autoparts.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Supplies the dropdown values for the "find parts for my vehicle" feature. */
@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    public List<String> getMakes() {
        return vehicleRepository.findAllMakes();
    }

    public List<String> getModels(String make) {
        return vehicleRepository.findModelsByMake(make);
    }

    public List<Integer> getYears(String make, String model) {
        return vehicleRepository.findYears(make, model);
    }
}
