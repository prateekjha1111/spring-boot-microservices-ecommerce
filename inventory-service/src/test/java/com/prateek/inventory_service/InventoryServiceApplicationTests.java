package com.prateek.inventory_service;

import com.prateek.inventory_service.model.Inventory;
import com.prateek.inventory_service.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class InventoryServiceApplicationTests {

	@Container
	static MySQLContainer<?> mySQLContainer = new MySQLContainer<>("mysql:8.0");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", mySQLContainer::getJdbcUrl);
		registry.add("spring.datasource.username", mySQLContainer::getUsername);
		registry.add("spring.datasource.password", mySQLContainer::getPassword);
	}

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private InventoryRepository inventoryRepository;

	@BeforeEach
	void setUp() {
		inventoryRepository.deleteAll();

		Inventory inStockItem = new Inventory();
		inStockItem.setSkuCode("iphone_15");
		inStockItem.setQuantity(100);

		Inventory outOfStockItem = new Inventory();
		outOfStockItem.setSkuCode("iphone_15_red");
		outOfStockItem.setQuantity(0);

		inventoryRepository.saveAll(List.of(inStockItem, outOfStockItem));
	}

	@Test
	void shouldCheckStockForMultipleSkus() throws Exception {
		mockMvc.perform(get("/api/inventory")
						.param("skuCode", "iphone_15", "iphone_15_red"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].skuCode").value("iphone_15"))
				.andExpect(jsonPath("$[0].inStock").value(true))
				.andExpect(jsonPath("$[1].skuCode").value("iphone_15_red"))
				.andExpect(jsonPath("$[1].inStock").value(false));
	}

	@Test
	void shouldReturnEmptyListForUnknownSku() throws Exception {
		mockMvc.perform(get("/api/inventory")
						.param("skuCode", "unknown_sku"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));
	}
}