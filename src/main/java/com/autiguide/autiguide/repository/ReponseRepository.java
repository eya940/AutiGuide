package com.autiguide.autiguide.repository;

import com.autiguide.autiguide.entity.Reponse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReponseRepository extends JpaRepository<Reponse, Long> {

    List<Reponse> findByResultat_IdOrderByIdAsc(Long resultatId);
}