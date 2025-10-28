package com.tweb.ideashop.persistance.repository;

import com.tweb.ideashop.persistance.entity.ConfirmationEmail;
import com.tweb.ideashop.persistance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConfirmationEmailRepository extends JpaRepository<ConfirmationEmail, UUID>{
    Optional<ConfirmationEmail> findById(UUID id);
    Optional<ConfirmationEmail> findByUser(User user);
}
