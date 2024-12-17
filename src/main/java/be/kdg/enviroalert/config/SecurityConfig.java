package be.kdg.enviroalert.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import be.kdg.enviroalert.service.CustomUserDetailsService;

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
     * Configures HTTP security settings, including access control and form login.
     *
     * @param http the HttpSecurity object to configure.
     * @return SecurityFilterChain for Spring Security.
     * @throws Exception in case of configuration errors.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Disable CSRF for simplicity
                .authorizeRequests(auth -> auth
                        .requestMatchers("/", "/Signup", "/Login", "/Home", "/css/**", "/contact",
                                "/Guide", "/team", "/FAQ", "/api/sensor-data/data").permitAll() // Public pages
                        .requestMatchers("/GasLeakReports/**", "/AddDevice").authenticated() // Requires login
                        .requestMatchers("/admin/**").hasRole("ADMIN") // Requires ADMIN role
                        .anyRequest().authenticated() // Catch-all for any other secured endpoints
                )
                .formLogin(form -> form
                        .loginPage("/Login")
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

    /**
     * Configures authentication manager to use CustomUserDetailsService for user authentication.
     *
     * @param auth AuthenticationManagerBuilder for configuring user details.
     * @throws Exception if configuration fails.
     */
    @Autowired
    public void configureGlobal(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder());
    }
}