package com.tien.oauth2_resourceserver.config;

import com.tien.oauth2_resourceserver.entity.Client;
import com.tien.oauth2_resourceserver.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Optional;
import java.util.UUID;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class AuthorizationConfig {
    private final UserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http) throws Exception {
        // Tạo config cho Authorization Server
        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer =
                new OAuth2AuthorizationServerConfigurer();

        http
                // Áp dụng config cho Authorization Server
                .securityMatcher(authorizationServerConfigurer.getEndpointsMatcher())
                .with(authorizationServerConfigurer, (config) -> {
                    // Bật OpenID Connect nếu muốn
                    config.oidc(Customizer.withDefaults());
                })
                // Xử lý exception cho các request chưa xác thực
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(
                                new org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint("/login")
                        )
                )
                // Hỗ trợ login form cho người dùng
                .formLogin(Customizer.withDefaults());

        return http.build();
    }
    @Bean
    public AuthenticationProvider authenticationProvider() {
        //cấu hình tạo ra để xác thực db bằng UserDetailsService
        DaoAuthenticationProvider daoProvider = new DaoAuthenticationProvider();
        //dùng password encoder ở login và encode để so sáng với password ở db
        daoProvider.setPasswordEncoder(passwordEncoder());
        //dùng userDetail để tìm user trong db
        daoProvider.setUserDetailsService(userDetailsService);
        return daoProvider;
    }
    @Bean
    @Order(2)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authz -> authz.anyRequest().authenticated())
                .formLogin(Customizer.withDefaults());
        return http.build();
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
                if (findResult.isEmpty()) return null;
                Client clientInDb = findResult.get();
                return RegisteredClient.withId(UUID.randomUUID().toString())
                        .clientId(clientInDb.getClientId())
                        .clientName(clientInDb.getClientName())
                        .clientSecret(clientInDb.getClientSecret())
                        .scope(clientInDb.getScope())
                        //cau hinh cach nay la gui luon Client Id va client Secret den de lay ve token
                        //dung cho ung dung ma khong co nguoi dung tham gia
                        //do khong can code khong can user login
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                        .redirectUri(clientInDb.getRedirectUrl())
                        //cau hinh cach gui client_id va client secret de xac thuc
                        //tien
                        //gui trong body cua request post
                        .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                        .build();
            }
        };
    }
}
