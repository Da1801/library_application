package be.ucll.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import be.ucll.model.User;

@Repository 
public interface UserRepository extends JpaRepository<User, Long> {


    List<User> findByAgeGreaterThan(int age);

    List<User> findByAgeBetween(int min, int max);

    List<User> findByNameContaining(String name);

    boolean existsByEmail(String email);

    User findByEmail(String email);

    Optional<User> findFirstByOrderByAgeDesc();

    List<User> findByProfileInterestsContaining(String interest);

    List<User> findByProfileInterestsContainingAndAgeGreaterThanOrderByProfileLocation(String interest, int age);
}