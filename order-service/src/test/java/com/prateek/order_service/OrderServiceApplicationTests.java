package com.prateek.order_service;

import com.prateek.order_service.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@Testcontainers
@AutoConfigureMockMvc
class OrderServiceApplicationTests {

	@Container
	static MySQLContainer<?> mySQLContainer = new MySQLContainer<>("mysql:8.0");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", mySQLContainer::getJdbcUrl);
		registry.add("spring.datasource.username", mySQLContainer::getUsername);
		registry.add("spring.datasource.password", mySQLContainer::getPassword);
	}

	@TestConfiguration
	static class TestRestClientConfig {
		private static final RestClient.Builder BUILDER = RestClient.builder();
		static final MockRestServiceServer MOCK_SERVER = MockRestServiceServer.bindTo(BUILDER).build();

		@Bean
		@Primary
		public RestClient mockRestClient() {
			return BUILDER.build();
		}
	}

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private OrderRepository orderRepository;

	@BeforeEach
	void setUp() {
		orderRepository.deleteAll();
		TestRestClientConfig.MOCK_SERVER.reset();
	}

	@Test
	void shouldCreateOrder() throws Exception {
		TestRestClientConfig.MOCK_SERVER
				.expect(requestTo("http://inventory-service/api/inventory?skuCode=iphone_15"))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withSuccess("""
                        [
                          {
                            "skuCode": "iphone_15",
                            "inStock": true
                          }
                        ]
                        """, MediaType.APPLICATION_JSON));

		String orderRequestJson = """
                {
                  "orderLineItemsDtoList": [
                    {
                      "skuCode": "iphone_15",
                      "price": 79900,
                      "quantity": 1
                    }
                  ]
                }
                """;

		mockMvc.perform(post("/api/order")
						.contentType(MediaType.APPLICATION_JSON)
						.content(orderRequestJson))
				.andExpect(status().isCreated());

		TestRestClientConfig.MOCK_SERVER.verify();
		assertEquals(1, orderRepository.findAll().size());
	}
}