package be.kdg.enviroalert.config;

import be.kdg.enviroalert.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration for the application.
 * This class configures Spring Security for role-based access control,
 * login, logout, and password encoding.
 */
@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    /**
     * Configures password encoding for user credentials.
     *
     * @return BCryptPasswordEncoder instance for secure password hashing.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configures the AuthenticationManager to use CustomUserDetailsService
     * and the PasswordEncoder bean.
     *
     * @param http The HttpSecurity to configure authentication.
     * @return AuthenticationManager bean for Spring Security.
     * @throws Exception In case of configuration issues.
     */
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        AuthenticationManagerBuilder authBuilder =
                http.getSharedObject(AuthenticationManagerBuilder.class);
        authBuilder
                .userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());
        return authBuilder.build();
    }

    /**
     * Configures HTTP security, including access control for static resources, form-based login,
     * logout, and CSRF handling. Permits anonymous access to defined static paths, while protecting
     * others requiring authentication and specific roles.
     *
     * @param http The HttpSecurity instance to configure.
     * @return The configured SecurityFilterChain.
     * @throws Exception If a security configuration error occurs.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http

                .csrf(csrf -> csrf.ignoringRequestMatchers("/addArduino", "/editSensor", "/deleteSensor", "/api/**"))
                .authorizeHttpRequests(auth -> auth
                        // Allow static resources and webjars without authentication
                        .requestMatchers("/Login", "/api/**", "/webjars/**", "/css/**", "/javascript/**", "/images/**").permitAll()

                        // Other public endpoints
                        .requestMatchers("/Signup", "/SignupUser", "/Login", "/Home", "/contact", "/Guide", "/team", "/FAQ", "/api/**").permitAll()
                        .requestMatchers("/ws-endpoint").permitAll()

                        // Protected endpoints
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/GasLeakReports/**", "/AddDevice", "/addArduino", "/editSensor", "/deleteSensor").authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/Login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/Home", true)
                        .failureUrl("/Login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/Login")
                        .permitAll()
                );

        return http.build();
    }
}