package com.example.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@SpringBootTest
class BackendApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void publicCampusAndNewsApisReturnSeedData() throws Exception {
		mockMvc.perform(get("/api/campuses"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].code").value("DEMO"));

		mockMvc.perform(get("/api/news"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].slug").value("welcome-to-campusmap"));
	}

	@Test
	void protectedMeEndpointsRequireToken() throws Exception {
		mockMvc.perform(get("/api/me/schedule"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void validJwtCanReadAndCreateSchedule() throws Exception {
		mockMvc.perform(get("/api/me/schedule?date=2026-05-01")
						.with(jwt().jwt(token -> token.subject("demo-user"))))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/me/schedule")
						.with(jwt().jwt(token -> token.subject("demo-user")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "subjectName": "Algorithms",
								  "roomText": "D204",
								  "placeId": "33333333-3333-3333-3333-333333333332",
								  "startsAt": "2026-05-01T13:00:00",
								  "endsAt": "2026-05-01T15:00:00",
								  "reminderMinutesBefore": 10,
								  "colorHex": "#2F80ED"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.subjectName").value("Algorithms"));
	}

	@Test
	void scheduleValidationRejectsInvalidTimes() throws Exception {
		mockMvc.perform(post("/api/me/schedule")
						.with(jwt().jwt(token -> token.subject("demo-user")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "subjectName": "Algorithms",
								  "startsAt": "2026-05-01T15:00:00",
								  "endsAt": "2026-05-01T13:00:00",
								  "colorHex": "#2F80ED"
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("endsAt must be after startsAt"));
	}

	@Test
	void routeApiFindsSeedPath() throws Exception {
		mockMvc.perform(post("/api/routes")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "originPlaceId": "33333333-3333-3333-3333-333333333332",
								  "destinationPlaceId": "33333333-3333-3333-3333-333333333333",
								  "mode": "walk"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.distanceMeters").value(340))
				.andExpect(jsonPath("$.edges", hasSize(3)));
	}

}
