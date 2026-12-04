package com.dulceantojo.pasteleria.repository;

import com.dulceantojo.pasteleria.domain.CategoriaPostre;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaPostreRepository extends JpaRepository<CategoriaPostre, Integer> {

    List<CategoriaPostre> findAllByActivoTrue();
}