package com.restaureserva.repository;

import com.restaureserva.model.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MesaRepository extends JpaRepository<Mesa, Long> {
    List<Mesa> findByActivaTrue();
    List<Mesa> findByCapacidadGreaterThanEqual(Integer capacidad);
}
