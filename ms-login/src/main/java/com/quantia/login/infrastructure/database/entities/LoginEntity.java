package com.quantia.login.infrastructure.database.entities;
import com.quantia.login.domain.enums.RoleEnum;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Data
@Entity
@Table(name = "login")
@EntityListeners(AuditingEntityListener.class)
public class LoginEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String username;

    private String password;

    private RoleEnum roleEnum;

    @CreatedDate
    private LocalDate createdAt;

    @CreatedDate
    private LocalDate updatedAt;
}