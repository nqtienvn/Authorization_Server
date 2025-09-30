package com.tien.oauth2_resourceserver.config;

import com.tien.oauth2_resourceserver.entity.Client;
import com.tien.oauth2_resourceserver.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Optional;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
public class AuthorizationConfig {
    private final ClientRepository clientRepository;
    @Bean
     public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        //cau hinh ve authorization server: kieu chi chap nhan /oauth2
        httpSecurity.with(OAuth2AuthorizationServerConfigurer.authorizationServer(), Customizer.withDefaults());
        return httpSecurity.build();
    }
    @Bean
    RegisteredClientRepository registeredClientRepository(ClientRepository clientRepository) {
        return new RegisteredClientRepository() {
            @Override
            public void save(RegisteredClient registeredClient) {
                //dang ki 1 oauth2 app ben server

            }

            @Override
            public RegisteredClient findById(String id) {
                //tim mot outh app server
                return null;
            }
//đây là hàm mà xac thực xem authorization server có thằng client đăng kí không
            @Override
            public RegisteredClient findByClientId(String clientId) {
                //tim mot auth app dua tren client id
                Optional<Client> findResult = clientRepository.findByClientId(clientId);
                if(findResult.isEmpty()) return null;
                Client clientInDb = findResult.get();
                return RegisteredClient.withId(UUID.randomUUID().toString())
                        .clientId(clientInDb.getClientId())
                        .clientName(clientInDb.getClientName())
                        .clientSecret(clientInDb.getClientSecret())
                        .scope(clientInDb.getScope())
                        //cau hinh cach nay la gui luon Client Id va client Secret den de lay ve token
                        //dung cho ung dung ma khong co nguoi dung tham gia
                        //do khong can code khong can user login
                        .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                        //cau hinh cach gui client_id va client secret de xac thuc
                        //tien
                        //gui trong body cua request post
                        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                        .build();
            }
        };
    }
}
