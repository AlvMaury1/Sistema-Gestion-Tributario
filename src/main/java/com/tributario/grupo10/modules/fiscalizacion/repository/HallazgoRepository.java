package com.tributario.grupo10.modules.fiscalizacion.repository;

import com.tributario.grupo10.modules.fiscalizacion.entity.Hallazgo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HallazgoRepository extends JpaRepository<Hallazgo, Long> {

    List<Hallazgo> findByOrdenId(Long ordenId);
}
