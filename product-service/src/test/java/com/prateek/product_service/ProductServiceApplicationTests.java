package com.prateek.product_service;

import com.prateek.product_service.dto.ProductRequestDTO;
import com.prateek.product_service.model.Product;
import com.prateek.product_service.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ProductServiceApplicationTests {

	@Container
	static MongoDBContainer mongoDBContainer =
			new MongoDBContainer("mongo:8.0");

	@DynamicPropertySource
	static void setProperties(DynamicPropertyRegistry registry) {
		registry.add(
				"spring.mongodb.uri",
				mongoDBContainer::getReplicaSetUrl
		);
	}

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private ProductRepository productRepository;

	@BeforeEach
	void setUp() {
		productRepository.deleteAll();
	}

	@Test
	void shouldCreateProduct() throws Exception {

		ProductRequestDTO productRequestDTO =
				ProductRequestDTO.builder()
						.name("iPhone 16")
						.description("Apple smartphone")
						.price(new BigDecimal("79999.00"))
						.build();

		mockMvc.perform(
						MockMvcRequestBuilders
								.post("/api/product")
								.contentType(MediaType.APPLICATION_JSON)
								.content(objectMapper.writeValueAsString(productRequestDTO))
				)
				.andExpect(status().isCreated());

		Assertions.assertEquals(1, productRepository.findAll().size());
	}


	@Test
	void shouldGetAllProducts() throws Exception {

		Product product1 =
				Product.builder()
						.name("iPhone 16")
						.description("Apple smartphone")
						.price(new BigDecimal("79999.00"))
						.build();

		Product product2 =
				Product.builder()
						.name("iPhone 17")
						.description("Apple smartphone")
						.price(new BigDecimal("89999.00"))
						.build();

		productRepository.saveAll(List.of(product1, product2));

		mockMvc.perform(MockMvcRequestBuilders.get("/api/product"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}
}