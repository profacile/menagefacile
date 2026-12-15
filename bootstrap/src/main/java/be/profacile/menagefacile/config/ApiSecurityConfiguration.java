package be.profacile.menagefacile.config;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * JWT signé par un émetteur externe ; le subject est l’email du compte vérifié par les services.
 */
@Configuration
public class ApiSecurityConfiguration {
    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, Environment environment) throws Exception {
        return http.cors(cors -> {})
                .csrf(csrf -> csrf.disable())
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth -> {
                            auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
                            auth.requestMatchers(
                                            HttpMethod.GET,
                                            "/actuator/health",
                                            "/actuator/health/liveness",
                                            "/actuator/health/readiness")
                                    .permitAll();
                            auth.requestMatchers("/actuator/**").denyAll();
                            if (environment.acceptsProfiles(Profiles.of("local")))
                                auth.requestMatchers(HttpMethod.POST, "/api/auth/login")
                                        .permitAll();
                            auth.requestMatchers(HttpMethod.GET, "/api/services")
                                    .permitAll()
                                    .requestMatchers("/api/**")
                                    .authenticated()
                                    .anyRequest()
                                    .authenticated();
                        })
                .oauth2ResourceServer(
                        resource ->
                                resource.jwt(
                                        jwt -> {
                                            if (environment.acceptsProfiles(Profiles.of("prod"))) {
                                                var converter = new JwtAuthenticationConverter();
                                                converter.setPrincipalClaimName("email");
                                                jwt.jwtAuthenticationConverter(converter);
                                            }
                                        }))
                .build();
    }
}
