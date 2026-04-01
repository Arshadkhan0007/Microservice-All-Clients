package com.example.ProductService;

import com.example.ProductService.entity.Product;
import com.example.ProductService.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import java.util.List;

@SpringBootApplication
@EnableDiscoveryClient
public class InventoryServiceApplication implements CommandLineRunner {

	private final ProductRepository productRepository;

    public InventoryServiceApplication(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		productRepository.saveAll(List.of(
				new Product(0, "Laptop", 65000, 5, 10),
				new Product(0, "Mobile", 25000, 4, 25),
				new Product(0, "Tablet", 18000, 4, 15),
				new Product(0, "Headphones", 3000, 4, 40),
				new Product(0, "Keyboard", 1500, 4, 50),
				new Product(0, "Mouse", 800, 3, 60),
				new Product(0, "Monitor", 12000, 5, 12),
				new Product(0, "Printer", 9000, 4, 8),
				new Product(0, "Camera", 45000, 5, 6),
				new Product(0, "Smart Watch", 7000, 4, 20),
				new Product(0, "Speaker", 5000, 4, 18),
				new Product(0, "Router", 3500, 3, 30),
				new Product(0, "Power Bank", 1200, 4, 45),
				new Product(0, "External HDD", 6000, 5, 14),
				new Product(0, "Gaming Console", 38000, 5, 5)
		));
	}
}
