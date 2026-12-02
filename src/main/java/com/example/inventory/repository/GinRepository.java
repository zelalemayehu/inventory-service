package com.example.inventory.repository;

import com.example.inventory.entity.Gin;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GinRepository extends JpaRepository<Gin, Long> {
}
