package org.example.habitrabbit.Repositories;

import org.example.habitrabbit.Entities.TrackerEntity;
import org.example.habitrabbit.Entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// connects and speaks with database
@Repository
public interface UserRepository extends JpaRepository<UserEntity, String> {
    Optional<UserEntity> findById(Long userId);
    Optional<UserEntity> findByName(String username);
}
