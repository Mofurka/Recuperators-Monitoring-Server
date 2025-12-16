package ru.pss.monitoring.domain.model.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity для хранения данных счётчиков
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "meter_value")
public class MeterValueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Время снятия показаний
     */
    @Column(nullable = false)
    private LocalDateTime timestamp;

    /**
     * Связь с главной записью информации о рекуператоре
     */
    @OneToOne
    @JoinColumn(name = "recuperator_info_id", nullable = false)
    private RecuperatorInfoEntity recuperatorInfo;

    /**
     * Список данных счётчиков (INPUT и OUTPUT)
     */
    @OneToMany(mappedBy = "meterValue", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MeterDataEntity> meters = new ArrayList<>();

}

