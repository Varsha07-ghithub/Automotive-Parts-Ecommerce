package com.autoparts.config;

import com.autoparts.entity.*;
import com.autoparts.repository.CategoryRepository;
import com.autoparts.repository.ProductRepository;
import com.autoparts.repository.UserRepository;
import com.autoparts.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * Runs once at start-up and fills an EMPTY database with sample data:
 * categories, vehicles, products and the admin account.
 * If data already exists it does nothing, so restarting never creates duplicates.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CategoryRepository categoryRepository;
    private final VehicleRepository vehicleRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    public DataSeeder(CategoryRepository categoryRepository, VehicleRepository vehicleRepository,
                      ProductRepository productRepository, UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.vehicleRepository = vehicleRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedAdmin();
        if (categoryRepository.count() == 0) {
            seedCatalogue();
        }
    }

    private void seedAdmin() {
        String email = adminEmail.trim().toLowerCase();
        if (!userRepository.existsByEmail(email)) {
            User admin = new User();
            admin.setFullName("Store Admin");
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            log.info("Admin account created: {}", email);
        }
    }

    private void seedCatalogue() {
        // ---- Categories ----
        Category engine = category("Engine Parts", "Spark plugs, belts, pumps and engine oil");
        Category brake = category("Brake Parts", "Brake pads, discs, shoes and brake fluid");
        Category battery = category("Batteries", "Car batteries and battery accessories");
        Category filters = category("Filters", "Oil, air, cabin and fuel filters");
        Category tyres = category("Tyres", "Tubeless tyres for cars and SUVs");
        Category accessories = category("Accessories", "Mats, seat covers, cameras and more");

        // ---- Vehicles (sample data: 9 models x years 2018-2024) ----
        String[][] models = {
                {"Maruti Suzuki", "Swift"}, {"Maruti Suzuki", "Baleno"},
                {"Hyundai", "i20"}, {"Hyundai", "Creta"},
                {"Honda", "City"}, {"Toyota", "Innova Crysta"},
                {"Tata", "Nexon"}, {"Mahindra", "Thar"}, {"Mahindra", "Scorpio"}
        };
        List<Vehicle> vehicles = new ArrayList<>();
        for (String[] m : models) {
            for (int year = 2018; year <= 2024; year++) {
                Vehicle v = new Vehicle();
                v.setMake(m[0]);
                v.setModel(m[1]);
                v.setModelYear(year);
                vehicles.add(v);
            }
        }
        vehicles = vehicleRepository.saveAll(vehicles);

        // ---- Products (the last arguments list the models each part fits; none = fits all) ----
        // Engine
        product(vehicles, "Iridium Spark Plug Set (4 pcs)", "Long-life iridium spark plugs for smooth starts and better mileage.",
                "899", 60, "images/engine.svg", false, engine, "Swift", "Baleno", "i20", "City");
        product(vehicles, "Timing Belt Kit", "Complete timing belt kit with tensioner and idler pulley.",
                "3499", 15, "images/engine.svg", false, engine, "Swift", "Baleno", "City");
        product(vehicles, "Synthetic Engine Oil 5W-30 (3.5 L)", "Fully synthetic engine oil that protects in hot and heavy traffic conditions.",
                "2299", 80, "images/engine.svg", true, engine);
        product(vehicles, "Water Pump Assembly", "Durable aluminium water pump for efficient engine cooling.",
                "2899", 12, "images/engine.svg", false, engine, "Creta", "Nexon", "Innova Crysta");

        // Brakes
        product(vehicles, "Front Brake Pad Set", "Low-noise ceramic brake pads with strong stopping power.",
                "1799", 45, "images/brake.svg", true, brake, "Swift", "Baleno", "i20");
        product(vehicles, "Rear Brake Shoe Set", "Long-lasting rear brake shoes, easy to fit.",
                "1299", 30, "images/brake.svg", false, brake, "Swift", "Baleno", "City");
        product(vehicles, "Ventilated Brake Disc Rotor (Pair)", "Precision machined ventilated discs for cooler, safer braking.",
                "3299", 18, "images/brake.svg", false, brake, "City", "Creta", "Nexon");
        product(vehicles, "DOT 4 Brake Fluid (500 ml)", "High boiling point brake fluid suitable for all disc and drum brakes.",
                "349", 100, "images/brake.svg", false, brake);

        // Batteries
        product(vehicles, "12V 45Ah Car Battery", "Maintenance-free battery with 48 months warranty.",
                "4999", 25, "images/battery.svg", false, battery, "Swift", "Baleno", "i20", "Nexon");
        product(vehicles, "12V 65Ah Heavy Duty Battery", "High-capacity battery for SUVs and diesel engines.",
                "6999", 20, "images/battery.svg", true, battery, "Creta", "Innova Crysta", "Thar", "Scorpio");
        product(vehicles, "Battery Terminal Clamp Set", "Corrosion-resistant lead terminal clamps (pair).",
                "299", 120, "images/battery.svg", false, battery);
        product(vehicles, "Jump Start Cable 500A", "Heavy-gauge 2.5 m jump leads with insulated clamps.",
                "599", 70, "images/battery.svg", false, battery);

        // Filters
        product(vehicles, "Spin-on Oil Filter", "High-efficiency oil filter that traps harmful particles.",
                "349", 150, "images/filter.svg", false, filters);
        product(vehicles, "Air Filter Element", "Washable high-flow air filter for better engine breathing.",
                "499", 90, "images/filter.svg", false, filters, "Swift", "Baleno", "i20", "City");
        product(vehicles, "Cabin AC Filter", "Activated carbon cabin filter that removes dust and odours.",
                "449", 110, "images/filter.svg", true, filters);
        product(vehicles, "Diesel Fuel Filter", "Water-separating fuel filter for diesel engines.",
                "649", 55, "images/filter.svg", false, filters, "Creta", "Nexon", "Innova Crysta", "Thar", "Scorpio");

        // Tyres
        product(vehicles, "185/65 R15 Tubeless Tyre", "All-season tyre with excellent grip on wet roads.",
                "4599", 40, "images/tyre.svg", false, tyres, "Swift", "City");
        product(vehicles, "195/55 R16 Tubeless Tyre", "Quiet, fuel-efficient tyre for hatchbacks.",
                "5299", 36, "images/tyre.svg", false, tyres, "Baleno", "i20");
        product(vehicles, "215/60 R17 Tubeless Tyre", "Durable SUV tyre built for city and highway driving.",
                "7499", 28, "images/tyre.svg", true, tyres, "Creta", "Nexon");
        product(vehicles, "235/65 R17 All-Terrain Tyre", "Rugged all-terrain tyre with deep tread.",
                "9299", 16, "images/tyre.svg", false, tyres, "Innova Crysta", "Scorpio", "Thar");

        // Accessories
        product(vehicles, "3D Floor Mat Set", "Waterproof anti-slip floor mats, full cabin set.",
                "1499", 50, "images/accessories.svg", false, accessories);
        product(vehicles, "Premium Leatherette Seat Covers", "Comfortable breathable seat covers for front and rear seats.",
                "3999", 22, "images/accessories.svg", true, accessories);
        product(vehicles, "Full HD Dash Camera", "1080p dash cam with night vision and loop recording.",
                "3499", 35, "images/accessories.svg", false, accessories);
        product(vehicles, "12V Car Vacuum Cleaner", "Compact, powerful handheld vacuum that plugs into the car socket.",
                "1299", 40, "images/accessories.svg", false, accessories);
        product(vehicles, "Magnetic Phone Holder", "Strong magnetic dashboard mobile holder with 360 degree rotation.",
                "399", 95, "images/accessories.svg", false, accessories);

        log.info("Sample catalogue created: {} categories, {} vehicles, {} products",
                categoryRepository.count(), vehicleRepository.count(), productRepository.count());
    }

    private Category category(String name, String description) {
        Category c = new Category();
        c.setName(name);
        c.setDescription(description);
        return categoryRepository.save(c);
    }

    /** Saves one product and links it to every vehicle whose model is in fitsModels (or all if empty). */
    private void product(List<Vehicle> allVehicles, String name, String description, String price, int stock,
                         String image, boolean featured, Category category, String... fitsModels) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setStockQuantity(stock);
        p.setImageUrl(image);
        p.setFeatured(featured);
        p.setCategory(category);

        List<String> fits = Arrays.asList(fitsModels);
        Set<Vehicle> compatible = new HashSet<>();
        for (Vehicle v : allVehicles) {
            if (fits.isEmpty() || fits.contains(v.getModel())) {
                compatible.add(v);
            }
        }
        p.setCompatibleVehicles(compatible);
        productRepository.save(p);
    }
}
