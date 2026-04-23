package com.example.ubstestapplication.repository;

import com.example.ubstestapplication.model.Address;
import com.example.ubstestapplication.model.User;
import com.example.ubstestapplication.repository.entity.AddressEmbeddable;
import com.example.ubstestapplication.repository.entity.UserEntity;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("h2")
public class H2UserRepository implements UserRepository {

    private final JpaUserStore jpaUserStore;

    public H2UserRepository(JpaUserStore jpaUserStore) {
        this.jpaUserStore = jpaUserStore;
    }

    @Override
    public void save(User user) {
        jpaUserStore.save(toEntity(user));
    }

    @Override
    public List<User> findAll() {
        return jpaUserStore.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    private UserEntity toEntity(User user) {
        Address address = user.getAddress();
        return new UserEntity(
                user.getUsername(),
                user.getEmail(),
                new AddressEmbeddable(
                        address.getStreet(),
                        address.getCity(),
                        address.getCountry()
                )
        );
    }

    private User toDomain(UserEntity entity) {
        AddressEmbeddable address = entity.getAddress();
        return new User(
                entity.getUsername(),
                entity.getEmail(),
                new Address(
                        address.getStreet(),
                        address.getCity(),
                        address.getCountry()
                )
        );
    }
}
