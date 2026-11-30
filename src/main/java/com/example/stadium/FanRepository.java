package com.example.stadium;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FanRepository extends JpaRepository<Fan, Long> {

    List<Fan> findByPreferredStandIgnoreCase(String preferredStand);

    long countByPreferredStandIgnoreCase(String preferredStand);
}
