package org.webback.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.webback.entity.User;

import java.util.List;

public interface UserRepository extends JpaRepository<User,Long> {

    User findByUsername(String username);

    List<User> findByRole(String role);

}
