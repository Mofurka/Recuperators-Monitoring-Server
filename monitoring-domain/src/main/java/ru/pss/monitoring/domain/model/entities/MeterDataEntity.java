package ru.pss.monitoring.domain.model.entities;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity для хранения данных конкретного счётчика (INPUT или OUTPUT)
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "meter_data")
public class MeterDataEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Тип счётчика (INPUT или OUTPUT)
     */
    @Column(name = "meter_type", nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    private MeterType meterType;

    /**
     * Активная энергия в кВтч
     */
    @Column(name = "sum_active_power", nullable = false)
    private Double sumActivePower;

    /**
     * Реактивная энергия в кВАрч
     */
    @Column(name = "sum_reactive_power", nullable = false)
    private Double sumReactivePower;

    /**
     * Полная энергия в Вт
     */
    @Column(name = "total_power", nullable = false)
    private Double totalPower;

    /**
     * Косинус фи
     */
    @Column(name = "cos_phi_sum", nullable = false)
    private Double cosPhiSum;

    /**
     * Связь с MeterValue
     */
    @ManyToOne
    @JoinColumn(name = "meter_value_id", nullable = false)
    private MeterValueEntity meterValue;

    /**
     * Данные по фазам (L1, L2, L3)
     */
    @OneToMany(mappedBy = "meterData", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PhaseDataEntity> phases = new ArrayList<>();

    /**
     * Добавляет PhaseData и устанавливает двунаправленную связь
     */
    public void addPhaseData(PhaseDataEntity phaseData) {
        if (phaseData == null) {
            return;
        }
        phases.add(phaseData);
        phaseData.setMeterData(this);
    }

    /**
     * Устанавливает список PhaseData и связывает каждый с этим MeterData
     */
    public void setPhases(List<PhaseDataEntity> phases) {
        if (this.phases == null) {
            this.phases = new ArrayList<>();
        }
        this.phases.clear();
        if (phases != null) {
            phases.forEach(this::addPhaseData);
        }
    }

    public enum MeterType {
        INPUT,
        OUTPUT
    }
}

