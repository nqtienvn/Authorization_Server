package com.tien.oauth2_resourceserver;

import com.tien.oauth2_resourceserver.entity.Client;
import com.tien.oauth2_resourceserver.repository.ClientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.Rollback;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@AutoConfigureTestDatabase(replace =  AutoConfigureTestDatabase.Replace.NONE)
@Rollback(value = false)
public class ClientRepositoryTests {

    @Autowired
    private ClientRepository clientRepository;

    @Test
    public void testAddClient() {
        Client newClient = new Client();
        newClient.setClientId("client-1");
        newClient.setClientName("tien1");
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        newClient.setClientSecret(encoder.encode("secret"));
        newClient.setScope("write");
        newClient.setRedirectUrl("http://localhost:9090/home");
        Client savedClient = clientRepository.save(newClient);
        //ddaay la kiem tra test
        //no se fail test neu k tao dc ra client
        assertThat(savedClient.getId()).isNotNull();
    }
}
