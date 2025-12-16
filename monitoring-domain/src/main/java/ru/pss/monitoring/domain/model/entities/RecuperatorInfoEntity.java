package ru.pss.monitoring.domain.model.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "recuperator_info")
public class RecuperatorInfoEntity {

    @Id
    @Column(length = 50, unique = true, nullable = false)
    private String id;

    /**
     * Версия протокола (строка вида "1.0.0")
     */
    @Column(nullable = false, length = 20)
    private String version;

    /**
     * Данные счётчиков (INPUT_METER и OUTPUT_METER)
     */
    @OneToOne(mappedBy = "recuperatorInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private MeterValueEntity meterValue;

    /**
     * Данные рекуператора (состояние, температуры, режимы)
     */
    @OneToOne(mappedBy = "recuperatorInfo", cascade = CascadeType.ALL, orphanRemoval = true)
    private RecuperatorStateEntity recuperatorState;

    /**
     * Время создания записи
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Время последнего обновления
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void setMeterValue(MeterValueEntity meterValue) {
        if (this.meterValue != null) {
            this.meterValue.setRecuperatorInfo(null);
        }
        this.meterValue = meterValue;
        if (meterValue != null) {
            meterValue.setRecuperatorInfo(this);
        }
    }

    public void setRecuperatorState(RecuperatorStateEntity recuperatorState) {
        if (this.recuperatorState != null) {
            this.recuperatorState.setRecuperatorInfo(null);
        }
        this.recuperatorState = recuperatorState;
        if (recuperatorState != null) {
            recuperatorState.setRecuperatorInfo(this);
        }
    }
}

