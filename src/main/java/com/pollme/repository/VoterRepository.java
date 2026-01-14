package com.pollme.repository;

import com.pollme.entity.Voter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoterRepository extends JpaRepository<Voter, Long> {

    Optional<Voter> findByPesel(String pesel);

    boolean existsByPesel(String pesel);
}
