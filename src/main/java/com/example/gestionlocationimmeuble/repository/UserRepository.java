package com.example.gestionlocationimmeuble.repository;

import com.example.gestionlocationimmeuble.entity.Users;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<Users, Long> {
    Page<Users> findAll(Pageable pageable);
    Optional<Users> findByEmail(String email);
    List<Users> findByRole(Users.Role role);



}
