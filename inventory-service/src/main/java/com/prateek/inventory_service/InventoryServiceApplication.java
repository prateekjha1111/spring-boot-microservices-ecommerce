package com.prateek.inventory_service;

import com.prateek.inventory_service.model.Inventory;
import com.prateek.inventory_service.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryServiceApplication.class, args);
	}

	@Bean
	public CommandLineRunner loadData(InventoryRepository inventoryRepository) {
		return args -> {
			if (inventoryRepository.count() == 0) {
				Inventory item1 = new Inventory();
				item1.setSkuCode("iphone_15");
				item1.setQuantity(100);

				Inventory item2 = new Inventory();
				item2.setSkuCode("iphone_15_red");
				item2.setQuantity(0);

				inventoryRepository.save(item1);
				inventoryRepository.save(item2);
			}
		};
	}
}