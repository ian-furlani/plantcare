package si.uni.lj.fri.plantcare.persistence.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import si.uni.lj.fri.plantcare.persistence.model.User;

import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String email;

    public UUID getId() {
        return id;
    }

    static UserEntity fromDomain(User user) {
        UserEntity entity = new UserEntity();
        entity.map(user);
        return entity;
    }

    void map(User user) {
        username = user.username();
        email = user.email();
    }

    User toDomain() {
        return new User(id, username, email);
    }
}
