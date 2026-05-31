package com.sro.authclient;

import com.sro.authclient.client.AuthServiceClient;
import com.sro.authclient.client.TokenPropagationInterceptor;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;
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
    @ConditionalOnMissingBean(name = "tokenPropagationExchangeFilter")
    @ConditionalOnClass(name = "org.springframework.web.reactive.function.client.ExchangeFilterFunction")
    public static BeanDefinitionRegistryPostProcessor webfluxFilterRegistrar() {
        return registry -> {
            registry.registerBeanDefinition("tokenPropagationExchangeFilter",
                    BeanDefinitionBuilder
                            .rootBeanDefinition("com.sro.authclient.client.TokenPropagationExchangeFilter")
                            .getBeanDefinition());
        };
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(RestClient.class)
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(RestClient.class)
    public AuthServiceClient authServiceClient(RestClient.Builder builder, AuthClientProperties properties) {
        return new AuthServiceClient(builder, properties.getServiceUrl());
    }
}
