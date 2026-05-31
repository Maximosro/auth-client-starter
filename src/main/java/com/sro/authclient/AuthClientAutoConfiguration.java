package com.sro.authclient;

import com.sro.authclient.client.TokenPropagationExchangeFilter;
import com.sro.authclient.client.TokenPropagationInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@ConditionalOnClass({OncePerRequestFilter.class, SecurityFilterChain.class})
@EnableConfigurationProperties(AuthClientProperties.class)
@Import(DefaultSecurityConfig.class)
public class AuthClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtTokenProvider jwtTokenProvider(AuthClientProperties properties) {
        return new JwtTokenProvider(properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider tokenProvider) {
        return new JwtAuthenticationFilter(tokenProvider);
    }

    @Bean
    @ConditionalOnMissingBean
    public TokenPropagationInterceptor tokenPropagationInterceptor() {
        return new TokenPropagationInterceptor();
    }

    @Bean
    @ConditionalOnMissingBean
    public TokenPropagationExchangeFilter tokenPropagationExchangeFilter() {
        return new TokenPropagationExchangeFilter();
    }
}
