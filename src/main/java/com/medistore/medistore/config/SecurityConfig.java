package com.medistore.medistore.config;

import com.medistore.medistore.security.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@Order(0)
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, UserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    private static final String[] STAFF_CREATE_PATHS = new String[] {
            "/api/staff", "/api/staff/", "/api/staff/create", "/api/staff/create/",
            "/api/staff/create-from-ui", "/api/staff/create-from-ui/",
            "/api/staffs", "/api/staffs/", "/api/staffs/create", "/api/staffs/create/",
            "/api/staffs/create-from-ui", "/api/staffs/create-from-ui/"
    };

    private static final String[] REFUND_BASES = new String[] {
            "/api/refunds/**", "/api/refund-orders/**", "/api/orders/refunds/**", "/api/refund/**"
    };

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider();
        p.setUserDetailsService(userDetailsService);
        p.setPasswordEncoder(passwordEncoder());
        return p;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Admin-only
                        .requestMatchers("/api/settings/**").hasRole("ADMIN")

                        // Staff writes (explicit creates + wildcards)
                        .requestMatchers(HttpMethod.POST, STAFF_CREATE_PATHS).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,   "/api/staff/**", "/api/staffs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    "/api/staff/**", "/api/staffs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,  "/api/staff/**", "/api/staffs/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/staff/**", "/api/staffs/**").hasRole("ADMIN")

                        // Refund writes
                        .requestMatchers(HttpMethod.POST,   REFUND_BASES).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,    REFUND_BASES).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH,  REFUND_BASES).hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, REFUND_BASES).hasRole("ADMIN")

                        // Connectivity
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.HEAD, "/api/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").permitAll()

                        // Auth
                        .requestMatchers("/api/auth/**").permitAll()

                        // Everything else
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration cfg) throws Exception {
        return cfg.getAuthenticationManager();
    }
}
