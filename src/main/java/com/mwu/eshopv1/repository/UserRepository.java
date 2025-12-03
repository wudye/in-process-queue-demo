package com.mwu.eshopv1.repository;

import com.mwu.eshopv1.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean findByEmail(String email);

    boolean existsByEmail(String email);
}
