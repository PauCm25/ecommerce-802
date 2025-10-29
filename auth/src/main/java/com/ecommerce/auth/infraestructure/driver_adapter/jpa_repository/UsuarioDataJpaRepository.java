package com.ecommerce.auth.infraestructure.driver_adapter.jpa_repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioDataJpaRepository extends JpaRepository <UsuarioData, Long> {
    //se utiliza como puerto a los repositorios de la consulta SQL
    Optional<UsuarioData> findByEmail(String email);
}
