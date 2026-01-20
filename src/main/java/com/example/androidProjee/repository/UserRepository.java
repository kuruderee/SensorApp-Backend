package com.example.androidProjee.repository;

import com.example.androidProjee.entity.Role;
import com.example.androidProjee.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    User findByUsername(String username);

    List<User> findByKurumId(int kurum_id);
    long countByRole(Role role);
    long countByKurumIdAndRole(int kurumid, Role role);

    boolean existsByUsername(String username);
}
