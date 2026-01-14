package com.pollme.repository;

import com.pollme.entity.ElectionOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ElectionOptionRepository extends JpaRepository<ElectionOption, Long> {

    List<ElectionOption> findByElectionId(Long electionId);

    boolean existsByElectionIdAndName(Long electionId, String name);
}
