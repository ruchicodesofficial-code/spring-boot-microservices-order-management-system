package com.ruchicodes.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.core.convert.converter.Converter;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
public class GatewaySecurityConfig {

    @Bean
    public Converter<Jwt,Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter(){
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt->{
            Map<String,Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess==null){
                return List.of();
            }
            Object rolesObject = realmAccess.get("roles");
            if (!(rolesObject instanceof Collection<?>roles)){
                return List.of();
            }
            Collection<GrantedAuthority> authorities = new ArrayList<>();

            for (Object role: roles){
                authorities.add(new SimpleGrantedAuthority("ROLE_"+role));
            }
            return authorities;
        });
      return new ReactiveJwtAuthenticationConverterAdapter(converter);
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                                                         Converter<Jwt,Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter){
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange->exchange

                        .pathMatchers(HttpMethod.OPTIONS,"/**").permitAll()

                        //USER SERVICE
                        .pathMatchers(HttpMethod.GET,"/api/users","/api/users/**").hasAnyRole("USER","ADMIN")
                        .pathMatchers("/api/users/**").hasRole("ADMIN")

                        //PRODUCT SERVICE
                        .pathMatchers(HttpMethod.GET,"/api/products","api/products/**").hasAnyRole("USER","ADMIN")
                        .pathMatchers("/api/products/**").hasRole("ADMIN")

                        //ORDER SERVICE
                        .pathMatchers(HttpMethod.GET,"/api/orders","api/orders/**").hasAnyRole("USER","ADMIN")
                        .pathMatchers("/api/orders/**").hasRole("ADMIN")

                        //PAYMENT SERVICE
                        .pathMatchers(HttpMethod.GET,"/api/payments","api/payments/**").hasAnyRole("USER","ADMIN")
                        .pathMatchers(HttpMethod.POST,"/api/payments","/api/payments/**").hasAnyRole("USER","ADMIN")
                        .pathMatchers("/api/payments/**").hasRole("ADMIN")

                        //NOTIFICATION SERVICE
                        .pathMatchers(HttpMethod.GET,"/api/notifications","api/notifications/**").hasAnyRole("USER","ADMIN")
                        .pathMatchers("/api/notifications/**").hasRole("ADMIN")

                        //all remaining requests require authentication
                        .anyExchange().authenticated()
                )

                //enable jwt authentication
                .oauth2ResourceServer(oauth2->oauth2.jwt(jwt->
                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)
                )).build();
    }


}
