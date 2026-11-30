/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.system;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Restores the trailing-slash URL compatibility provided by Spring Framework 5.
 */
@Component
public class TrailingSlashConfiguration extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String requestUri = request.getRequestURI();
		if (requestUri.endsWith("/") && requestUri.length() > request.getContextPath().length() + 1) {
			requestUri = requestUri.substring(0, requestUri.length() - 1);
			String finalRequestUri = requestUri;
			filterChain.doFilter(new HttpServletRequestWrapper(request) {
				@Override
				public String getRequestURI() {
					return finalRequestUri;
				}

				@Override
				public StringBuffer getRequestURL() {
					return new StringBuffer(
							super.getRequestURL().toString().replace(request.getRequestURI(), finalRequestUri));
				}
			}, response);
			return;
		}
		filterChain.doFilter(request, response);
	}

}
