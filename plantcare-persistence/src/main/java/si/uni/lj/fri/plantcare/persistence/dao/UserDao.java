package si.uni.lj.fri.plantcare.persistence.dao;

import si.uni.lj.fri.plantcare.persistence.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserDao {

    User create(User user);

    boolean delete(UUID id);

    Optional<User> getById(UUID id);

    Optional<User> getByUsername(String username);

    List<User> getAll();

    boolean update(User user);
}
