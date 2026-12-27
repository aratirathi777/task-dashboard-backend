package com.arati.portfolio.tasks;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
}
interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByOwnerEmail(String ownerEmail, Pageable pageable);
    Optional<Task> findByIdAndOwnerEmail(Long id, String ownerEmail);
}
