package plugin.orng.auth;

import java.util.*;

import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.json.*;
import jakarta.annotation.*;
import lombok.extern.slf4j.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.boot.autoconfigure.condition.*;
import org.springframework.boot.context.properties.*;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.*;
import org.springframework.security.config.*;
import org.springframework.security.config.annotation.method.configuration.*;
import org.springframework.security.config.annotation.web.builders.*;
import org.springframework.security.config.annotation.web.configurers.*;
import org.springframework.security.config.http.*;
import org.springframework.security.web.*;
import org.springframework.security.web.access.*;
import org.springframework.security.web.authentication.*;
import org.springframework.web.cors.*;

import plugin.orng.auth.config.*;
import plugin.orng.auth.filter.*;
import plugin.orng.auth.handler.*;
import plugin.orng.auth.handler.strategy.*;
import plugin.orng.auth.utils.*;
import plugin.orng.auth.validator.*;

@Slf4j
@AutoConfiguration
@EnableMethodSecurity
@EnableConfigurationProperties({JwtVerificationProperties.class, CorsProperties.class})
public class OrngAuthAutoConfiguration {

    @PostConstruct
    public void init() {
        log.info("orng-auth-starter initialised!");
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtVerificationKeyProvider jwtVerificationKeyProvider(JwtVerificationProperties properties) {
        return new JwtVerificationKeyProvider(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtParser jwtParser(JwtVerificationKeyProvider keyProvider) {
        return new JwtParser(keyProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtValidator jwtValidator(JwtParser jwtParser) {
        return new JwtValidator(jwtParser);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAccessTokenValidator jwtAccessTokenValidator(
        JwtVerificationProperties properties,
        JwtParser jwtParser,
        JwtValidator jwtValidator
    ) {
        return new JwtAccessTokenValidator(properties, jwtParser, jwtValidator);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtFilter jwtFilter(
        JwtAccessTokenValidator validator,
        JwtAuthenticationEntryPoint entryPoint,
        JwtParser jwtParser
    ) {
        return new JwtFilter(validator, entryPoint, jwtParser);
    }

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
            .serializationInclusion(JsonInclude.Include.NON_NULL)
            .build();
    }

    @Bean
    @ConditionalOnMissingBean
    public AccessDeniedHandler accessDeniedHandler() {
        return new OrngAccessDeniedHandler(objectMapper());
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint() {
        return new JwtAuthenticationEntryPoint(objectMapper());
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtClaimProvider jwtClaimProvider(JwtParser jwtParser) {
        return new JwtClaimProvider(jwtParser);
    }

    @Bean
    public UnauthenticatedStrategy unauthenticatedDeniedStrategy() {
        return new UnauthenticatedStrategy();
    }

    @Bean
    public ForbiddenStrategy forbiddenDeniedStrategy() {
        return new ForbiddenStrategy();
    }

    @Bean
    public AuthorizationDeniedResolver authorizationDeniedResolver(
        List<AuthorizationDeniedStrategy> strategies
    ) {
        return new AuthorizationDeniedResolver(strategies);
    }

    @Bean
    public AuthenticationExceptionHandler authenticationExceptionHandler(
        AuthorizationDeniedResolver resolver
    ) {
        return new AuthenticationExceptionHandler(resolver);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties props) {
        log.info("CORS allowed origins: {}", props.getAllowedOrigins());

        CorsConfiguration configuration = new CorsConfiguration();

        if (!props.getAllowedOrigins().isEmpty()) {
            configuration.setAllowedOrigins(props.getAllowedOrigins());
        }

        configuration.setAllowedMethods(props.getAllowedMethods());
        configuration.setAllowedHeaders(props.getAllowedHeaders());
        configuration.setMaxAge(props.getMaxAge());
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        JwtFilter jwtFilter
    ) throws Exception {

        log.info("Setting orng-auth-starter filter chain");

        http.cors(Customizer.withDefaults());

        http.csrf(AbstractHttpConfigurer::disable);

        http.sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.authorizeHttpRequests(auth ->
            auth.anyRequest().permitAll());

        http.exceptionHandling(ex -> {
            ex.authenticationEntryPoint(jwtAuthenticationEntryPoint());
            ex.accessDeniedHandler(accessDeniedHandler());
        });

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
