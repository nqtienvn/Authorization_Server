package com.tien.oauth2_resourceserver.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "clients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
//tao app tren phan mem thu 3 de dang nhap
//phan mem nay chua thong tin qua nhung tai khoan cua phan mem nay
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String clientName; //ten cua app dang ki ben Authorization server
    String clientId;    //id cua app
    String clientSecret; //ma dinh danh, cccd
    String scope; //vai tro
    String redirectUrl;
}
