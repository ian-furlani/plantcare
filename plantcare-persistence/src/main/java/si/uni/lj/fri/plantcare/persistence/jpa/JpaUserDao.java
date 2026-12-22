package si.uni.lj.fri.plantcare.persistence.jpa;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import si.uni.lj.fri.plantcare.persistence.dao.UserDao;
import si.uni.lj.fri.plantcare.persistence.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class JpaUserDao implements UserDao {

    @Inject
    UserPanacheRepository repo;

    @Override
    @Transactional
    public User create(User user) {
        UserEntity entity = UserEntity.fromDomain(user);
        repo.persist(entity);
        return entity.toDomain();
    }

    @Override
    @Transactional
    public boolean delete(UUID id) {
        return repo.deleteById(id);
    }

    @Override
    public Optional<User> getById(UUID id) {
        return repo.findByIdOptional(id).map(UserEntity::toDomain);
    }

    @Override
    public Optional<User> getByUsername(String username) {
        return repo.findByUsername(username).map(UserEntity::toDomain);
    }

    @Override
    public List<User> getAll() {
        return repo.listAll().stream().map(UserEntity::toDomain).toList();
    }

    @Override
    @Transactional
    public boolean update(User user) {
        UserEntity entity = repo.findById(user.id());
        if (entity == null) {
            return false;
        }
        entity.map(user);
        return true;
    }
}
