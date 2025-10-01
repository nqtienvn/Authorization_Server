package com.tien.oauth2_resourceserver;

import com.tien.oauth2_resourceserver.entity.Client;
import com.tien.oauth2_resourceserver.entity.User;
import com.tien.oauth2_resourceserver.repository.ClientRepository;
import com.tien.oauth2_resourceserver.repository.UserRepository;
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
public class UserRegisterTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    public void testAddClient() {
        User newUser = new User();
        newUser.setName("tien1");
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        newUser.setPassword(encoder.encode("123"));
        User savedUser = userRepository.save(newUser);
        //ddaay la kiem tra test
        //no se fail test neu k tao dc ra client
        assertThat(savedUser.getId()).isNotNull();
    }
}
