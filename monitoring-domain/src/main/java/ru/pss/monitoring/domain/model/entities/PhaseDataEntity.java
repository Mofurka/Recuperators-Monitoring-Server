package ru.pss.monitoring.domain.model.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity для хранения данных по фазе (L1, L2 или L3)
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "phase_data")
public class PhaseDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phase_name", nullable = false, length = 2)
    @Enumerated(EnumType.STRING)
    private PhaseName phaseName;

    /**
     * Напряжение в В
     */
    @Column(nullable = false)
    private Double voltage;

    /**
     * Сила тока в А
     */
    @Column(nullable = false)
    private Double amperage;

    /**
     * Активная мощность в Вт
     */
    @Column(name = "active_power", nullable = false)
    private Double activePower;

    /**
     * Реактивная мощность в ВАр
     */
    @Column(name = "reactive_power", nullable = false)
    private Double reactivePower;

    /**
     * Косинус фи
     */
    @Column(name = "cos_phi", nullable = false)
    private Double cosPhi;

    /**
     * Связь с MeterData
     */
    @ManyToOne
    @JoinColumn(name = "meter_data_id", nullable = false)
    private MeterDataEntity meterData;

    public enum PhaseName {
        L1,
        L2,
        L3
    }
}

