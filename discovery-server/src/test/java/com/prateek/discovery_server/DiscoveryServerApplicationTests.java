package com.prateek.discovery_server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DiscoveryServerApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldRejectUnauthenticatedRequest() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void shouldAllowAuthenticatedDashboardAccess() throws Exception {
		mockMvc.perform(get("/")
						.with(httpBasic("eureka", "password")))
				.andExpect(status().isOk());
	}

	@Test
	void shouldAllowEurekaClientPostWithoutCsrfToken() throws Exception {
		mockMvc.perform(post("/eureka/apps/TEST-SERVICE")
						.with(httpBasic("eureka", "password")))
				.andExpect(result -> assertThat(result.getResponse().getStatus()).isNotIn(401, 403));
	}
}