package app.identity;

import static org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256;
import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

import java.time.Clock;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.annotation.web.configurers.RequestCacheConfigurer;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration(proxyBeanMethods = false)
class SecurityConfig {

    @Bean
    SecurityFilterChain security(HttpSecurity http, Clock clock) {
        var limit = new SignInLimit(clock);
        return http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, "/api/session", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/session", "/api/accounts").permitAll()
                        .requestMatchers("/api/**", "/actuator/**").authenticated()
                        .anyRequest().permitAll()) // the page itself
                .csrf(CsrfConfigurer::spa)
                .formLogin(login -> login
                        .loginPage("/")
                        .loginProcessingUrl("/api/session")
                        .usernameParameter("name")
                        .successHandler((request, response, account) -> {
                            limit.reset(request);
                            response.setStatus(HttpStatus.NO_CONTENT.value());
                        })
                        .failureHandler((request, response, problem) -> response.setStatus(HttpStatus.UNAUTHORIZED.value())))
                .logout(logout -> logout
                        .logoutRequestMatcher(pathPattern(HttpMethod.DELETE, "/api/session"))
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(problems -> problems.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .requestCache(RequestCacheConfigurer::disable)
                .addFilterBefore(limit, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    /** The stored hash starts with the name of the method, so a stronger one can be added later. */
    @Bean
    PasswordEncoder passwords() {
        var method = "pbkdf2-sha256-600k";
        return new DelegatingPasswordEncoder(method, Map.of(method, new Pbkdf2PasswordEncoder("", 16, 600_000, PBKDF2WithHmacSHA256)));
    }
}
