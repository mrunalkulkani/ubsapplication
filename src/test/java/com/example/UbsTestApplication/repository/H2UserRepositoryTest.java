package com.example.ubstestapplication.repository;

import com.example.ubstestapplication.model.Address;
import com.example.ubstestapplication.model.User;
import com.example.ubstestapplication.repository.entity.UserEntity;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class H2UserRepositoryTest {

    @Test
    void shouldSaveAndFindAllUsers() {
        JpaUserStore store = inMemoryJpaUserStore();
        H2UserRepository repository = new H2UserRepository(store);
        User user = new User("ahello123", "hello@abc.com",
                new Address("123 Hello Street", "Baroda", "India"));

        repository.save(user);

        List<User> users = repository.findAll();

        assertThat(users).hasSize(1);
        assertThat(users.getFirst().getUsername()).isEqualTo("ahello123");
        assertThat(users.getFirst().getAddress().getCity()).isEqualTo("Baroda");
    }

    private JpaUserStore inMemoryJpaUserStore() {
        List<UserEntity> entities = new ArrayList<>();
        return (JpaUserStore) Proxy.newProxyInstance(
                JpaUserStore.class.getClassLoader(),
                new Class<?>[]{JpaUserStore.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "save" -> {
                        UserEntity entity = (UserEntity) args[0];
                        entities.removeIf(existing -> existing.getUsername().equals(entity.getUsername()));
                        entities.add(entity);
                        yield entity;
                    }
                    case "findAll" -> List.copyOf(entities);
                    default -> throw new UnsupportedOperationException(method.getName());
                }
        );
    }
}
