package com.agrigov.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.agrigov.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

	// Dependency Injection
	public JwtAuthenticationFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		String path = request.getServletPath();
		if (path.equals("/auth/forgot-password")) {
			filterChain.doFilter(request, response);
			return; // Exit the method early so we don't try to process a token
		}

		// LOOK FOR THE TOKEN

		String header = request.getHeader("Authorization");

		// NO TOKEN OR WRONG FORMAT

		if (header == null || !header.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}

		// EXTRACT THE RAW TOKEN

		String token = header.substring(7);

		// VALIDATE THE TOKEN

		if (!jwtService.isTokenValid(token)) {
			filterChain.doFilter(request, response);
			return;
		}

		// EXTRACT USER DATA

		String email = jwtService.extractUsername(token);

		// CREATE AUTHENTICATION TICKET

		UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(email, token, // Credentials
				Collections.emptyList() // Authorities/Roles
		);

		// Store the authentication ticket in the SecurityContext.

		SecurityContextHolder.getContext().setAuthentication(authentication);

		// Now that the user is securely logged in, pass the request to the next filter
		// or the final Controller endpoint.
		filterChain.doFilter(request, response);
	}
}