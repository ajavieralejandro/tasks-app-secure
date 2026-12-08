package com.tasks.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(passwordEncoder());
        daoAuthenticationProvider.setUserDetailsService(userDetailsService);

        return daoAuthenticationProvider;

    }

    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {

        AuthenticationManagerBuilder authenticationManagerBuilder =
            http.getSharedObject(AuthenticationManagerBuilder.class);

        authenticationManagerBuilder.authenticationProvider(authenticationProvider());

        return authenticationManagerBuilder.build();

    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf((csrf) -> csrf.disable())
            .sessionManagement((sessionManagement) -> sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(new JwtAuthorizationFilter(tokenProvider, authenticationManager(http)), UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests((authorize) -> authorize
                // Added: static resources, frontend libraries, WebJars, SPA routes, and Swagger UI
                .requestMatchers(HttpMethod.GET,
                        "/",
                        "/index.html",
                        "/favicon.ico",
                        "/dashboard/**",
                        "/application/**",
                        "/webjars/**",
                        "/react-libs/**",
                        "/javascript-libs/**",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs/**"
                ).permitAll()

                // Added: public REST endpoints (login and read-only access)
                .requestMatchers(HttpMethod.POST, "/api/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/projects", "/api/projects/*", "/api/projects/*/tasks").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/tasks", "/api/tasks/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/comments/*").permitAll()

                // Added: ADMIN-only endpoints (users, projects, tasks management, task state)
                .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/projects").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/projects/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/projects/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/tasks").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/tasks/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/tasks/*").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/tasks/*/changeState").hasRole("ADMIN")

                // Added: USER-only endpoints (task resolution and progress)
                .requestMatchers(HttpMethod.POST, "/api/tasks/*/changeResolution").hasRole("USER")
                .requestMatchers(HttpMethod.POST, "/api/tasks/*/changeProgress").hasRole("USER")

                // Added: authenticated users (ADMIN or USER) can add comments
                .requestMatchers(HttpMethod.POST, "/api/comments").authenticated()

                .requestMatchers(HttpMethod.GET,
        "/",
        "/error",
        "/index.html",
        "/favicon.ico",
        "/dashboard",
        "/dashboard/**",
        "/application/**",
        "/webjars/**",
        "/react-libs/**",
        "/javascript-libs/**",
        "/css/**",
        "/js/**",
        "/images/**",
        "/swagger-ui.html",
        "/swagger-ui/**",
        "/v3/api-docs/**"
).permitAll()

                // Changed: default-deny policy instead of permitAll
                .anyRequest().denyAll());

        return http.build();

    }

}