package com.svetlecic.saldo.auth.config;

import com.svetlecic.saldo.auth.exception.LoginFailedException;
import com.svetlecic.saldo.auth.exception.NotSignedInException;
import com.svetlecic.saldo.auth.exception.RequestForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices.RememberMeTokenAlgorithm;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@RequiredArgsConstructor
class SecurityConfig {

    private static final String LOGIN_PATH = "/api/v1/auth/login";
    private static final String LOGOUT_PATH = "/api/v1/auth/logout";
    private static final String REMEMBER_ME_COOKIE = "saldo-remember-me";

    private final AuthProperties authProperties;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserDetailsService userDetailsService,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver) {
        var rememberMeServices = rememberMeServices(userDetailsService);

        return http
            .authorizeHttpRequests(requests -> requests
                .requestMatchers(HttpMethod.POST, LOGIN_PATH).permitAll()
                .requestMatchers("/actuator/health/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                .permitAll()
                .anyRequest().authenticated())
            .csrf(csrf -> csrf.spa())
            .formLogin(form -> form
                .loginPage(LOGIN_PATH)
                .loginProcessingUrl(LOGIN_PATH)
                .successHandler((request, response, authentication) ->
                    response.setStatus(HttpStatus.NO_CONTENT.value()))
                .failureHandler((request, response, exception) ->
                    handlerExceptionResolver.resolveException(request, response, null, new LoginFailedException())))
            .rememberMe(rememberMe -> rememberMe
                .key(authProperties.rememberMeKey())
                .rememberMeServices(rememberMeServices))
            .logout(logout -> logout
                .logoutUrl(LOGOUT_PATH)
                .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint((request, response, exception) ->
                    handlerExceptionResolver.resolveException(request, response, null, new NotSignedInException()))
                .accessDeniedHandler((request, response, exception) ->
                    handlerExceptionResolver.resolveException(request, response, null, new RequestForbiddenException())))
            .build();
    }

    @Bean
    UserDetailsService userDetailsService() {
        var user = User.withUsername(authProperties.username())
            .password(authProperties.passwordHash())
            .roles("USER")
            .build();
        return new InMemoryUserDetailsManager(user);
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private TokenBasedRememberMeServices rememberMeServices(UserDetailsService userDetailsService) {
        var rememberMeServices = new TokenBasedRememberMeServices(authProperties.rememberMeKey(), userDetailsService,
            RememberMeTokenAlgorithm.SHA256);
        rememberMeServices.setAlwaysRemember(true);
        rememberMeServices.setCookieName(REMEMBER_ME_COOKIE);
        rememberMeServices.setTokenValiditySeconds(Math.toIntExact(authProperties.rememberMeValidity().toSeconds()));
        rememberMeServices.setCookieCustomizer(cookie -> cookie.setAttribute("SameSite", "Lax"));
        return rememberMeServices;
    }
}
