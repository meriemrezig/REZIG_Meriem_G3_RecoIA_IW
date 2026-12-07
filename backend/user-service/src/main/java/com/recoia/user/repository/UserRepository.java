package com.recoia.user.repository;

import com.recoia.user.entity.Role;
import com.recoia.user.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRoleAndActiveTrue(Role role);

    @Query("select u.id from User u where u.role = :role and u.active = true order by u.id")
    List<Long> findActiveIdsByRole(@Param("role") Role role);
}
