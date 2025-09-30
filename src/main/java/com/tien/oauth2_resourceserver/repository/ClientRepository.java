package com.tien.oauth2_resourceserver.repository;

import com.tien.oauth2_resourceserver.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    //tao kho chua luu nhieu ung dung duoc dang ki o authorization server
    Optional<Client> findByClientId(String clientId);
}
