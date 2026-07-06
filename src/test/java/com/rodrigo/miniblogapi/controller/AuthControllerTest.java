package com.rodrigo.miniblogapi.controller;

import com.rodrigo.miniblogapi.entity.User;
import com.rodrigo.miniblogapi.repository.UserRepository;
import com.rodrigo.miniblogapi.support.ProblemTypes;
import com.rodrigo.miniblogapi.validation.StrongPassword;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

	private static final String VALID_PASSWORD = "Password1!";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Test
	void userCanRegister() throws Exception {
		mockMvc.perform(post("/api/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Test User",
								  "email": "test@example.com",
								  "password": "%s",
								  "password_confirmation": "%s"
								}
								""".formatted(VALID_PASSWORD, VALID_PASSWORD)))
				.andExpect(status().isCreated())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.data.user.id").exists())
				.andExpect(jsonPath("$.data.user.name").value("Test User"))
				.andExpect(jsonPath("$.data.user.email").value("test@example.com"))
				.andExpect(jsonPath("$.data.user.created_at").exists())
				.andExpect(jsonPath("$.data.token").value(matchesPattern("\\d+\\|.+")));

		userRepository.findByEmail("test@example.com").orElseThrow();
	}

	@Test
	void registerWithMismatchedPasswordConfirmationReturnsConfirmationError() throws Exception {
		mockMvc.perform(post("/api/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Test User",
								  "email": "mismatch@example.com",
								  "password": "%s",
								  "password_confirmation": "DifferentPassword1!"
								}
								""".formatted(VALID_PASSWORD)))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(content().contentType("application/problem+json"))
				.andExpect(jsonPath("$.type").value("http://localhost:8000/problems/validation-error"))
				.andExpect(jsonPath("$.errors.password[0]").value("The password confirmation does not match."));
	}

	@Test
	void registerWithWeakPasswordReturnsComplexityError() throws Exception {
		mockMvc.perform(post("/api/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Test User",
								  "email": "weak@example.com",
								  "password": "Password",
								  "password_confirmation": "Password"
								}
								"""))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(content().contentType("application/problem+json"))
				.andExpect(jsonPath("$.type").value("http://localhost:8000/problems/validation-error"))
				.andExpect(jsonPath("$.errors.password[0]").value(StrongPassword.MESSAGE));
	}

	@Test
	void userCanLoginWithValidCredentials() throws Exception {
		createUser("login@example.com", VALID_PASSWORD);

		mockMvc.perform(post("/api/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "login@example.com",
								  "password": "%s"
								}
								""".formatted(VALID_PASSWORD)))
				.andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.data.user.email").value("login@example.com"))
				.andExpect(jsonPath("$.data.token").value(matchesPattern("\\d+\\|.+")));
	}

	@Test
	void loginWithInvalidCredentialsReturnsInvalidCredentialsProblemType() throws Exception {
		createUser("login@example.com", VALID_PASSWORD);

		mockMvc.perform(post("/api/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "login@example.com",
								  "password": "wrong-password"
								}
								"""))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(content().contentType("application/problem+json"))
				.andExpect(jsonPath("$.type").value("http://localhost:8000/problems/" + ProblemTypes.INVALID_CREDENTIALS))
				.andExpect(jsonPath("$.title").value("Validation failed"));
	}

	@Test
	void loginWithMissingFieldsReturnsValidationProblemType() throws Exception {
		mockMvc.perform(post("/api/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isUnprocessableEntity())
				.andExpect(content().contentType("application/problem+json"))
				.andExpect(jsonPath("$.type").value("http://localhost:8000/problems/" + ProblemTypes.VALIDATION));
	}

	private void createUser(String email, String rawPassword) {
		User user = new User();
		user.setName("Test User");
		user.setEmail(email);
		user.setPassword(passwordEncoder.encode(rawPassword));
		userRepository.save(user);
	}

}
