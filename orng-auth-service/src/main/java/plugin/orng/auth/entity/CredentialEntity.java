package plugin.orng.auth.entity;

import java.time.*;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.*;

@Getter
@Setter
@Entity
@Table(name = "credentials")
public class CredentialEntity {

    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "salt", nullable = false)
    @NotBlank(message = "Соль пароля не может быть пустой")
    private String salt;

    @Column(name = "hash", nullable = false)
    @NotBlank(message = "Хеш пароля не может быть пустым")
    private String hash;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

}
