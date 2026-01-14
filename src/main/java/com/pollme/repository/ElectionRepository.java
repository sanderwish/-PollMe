package com.pollme.repository;

import com.pollme.entity.Election;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ElectionRepository extends JpaRepository<Election, Long> {

    boolean existsByName(String name);

    @EntityGraph(attributePaths = "options")
    Optional<Election> findById(Long id);

    @EntityGraph(attributePaths = "options")
    List<Election> findAll();

    @EntityGraph(attributePaths = "options")
    List<Election> findByActiveTrue();
}
