package ru.pss.monitoring.adapters.persistence.jpa;

import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.pss.monitoring.domain.model.entities.RecuperatorInfoEntity;

@Repository
public interface JpaRecuperatorInfoRepository extends JpaRepository<@NonNull RecuperatorInfoEntity, @NonNull String> {

}

