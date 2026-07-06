package com.rodrigo.miniblogapi.config;

import com.rodrigo.miniblogapi.security.BearerTokenAuthenticationFilter;
import com.rodrigo.miniblogapi.support.ProblemTypes;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final BearerTokenAuthenticationFilter bearerTokenAuthenticationFilter;

	private final ProblemTypes problemTypes;

	public SecurityConfig(
			BearerTokenAuthenticationFilter bearerTokenAuthenticationFilter,
			ProblemTypes problemTypes
	) {
		this.bearerTokenAuthenticationFilter = bearerTokenAuthenticationFilter;
		this.problemTypes = problemTypes;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/health", "/api/register", "/api/login").permitAll()
						.anyRequest().authenticated()
				)
				.exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
					response.setStatus(HttpStatus.UNAUTHORIZED.value());
					response.setContentType("application/problem+json");
					response.getWriter().write("""
							{"type":"%s","title":"Unauthorized","status":401,"detail":"Unauthenticated."}
							""".formatted(problemTypes.unauthorized()).trim());
				}))
				.addFilterBefore(bearerTokenAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
