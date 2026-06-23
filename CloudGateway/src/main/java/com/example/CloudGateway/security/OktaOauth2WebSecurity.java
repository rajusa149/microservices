package com.example.CloudGateway.security;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.server.DefaultServerOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.server.ServerOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.server.SecurityWebFilterChain;

import java.util.function.Consumer;

@Configuration
@EnableWebFluxSecurity
public class OktaOauth2WebSecurity {

    @Value("${auth0.audience}")
    private String audience;

    private final ReactiveClientRegistrationRepository repository;

    public OktaOauth2WebSecurity(ReactiveClientRegistrationRepository repository) {

        this.repository = repository;
    }

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http){
        http
                .authorizeExchange(authorizeExchangeSpec ->
                        authorizeExchangeSpec.anyExchange().authenticated())
                .oauth2Login(oAuth2LoginSpec ->
                        oAuth2LoginSpec.authorizationRequestResolver(
                                authorizationRequestResolver(repository) 
                        ));
         return http.build();
    }

    private ServerOAuth2AuthorizationRequestResolver authorizationRequestResolver(
            ReactiveClientRegistrationRepository repository
    ){
        DefaultServerOAuth2AuthorizationRequestResolver resolver
                =new DefaultServerOAuth2AuthorizationRequestResolver(repository);

        resolver.setAuthorizationRequestCustomizer(authBuilderCustomizer());

        return resolver;
    }

    private Consumer<OAuth2AuthorizationRequest.Builder> authBuilderCustomizer(){
        return customizer->customizer
                .additionalParameters(
                        params-> params.put("audience", audience));
    }
}
