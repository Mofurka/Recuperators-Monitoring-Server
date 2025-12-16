package ru.pss.monitoring.domain.model.entities;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity для хранения состояния рекуператора
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "recuperator_state")
public class RecuperatorStateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Главный выключатель
     */
    @Column(name = "main_sw", nullable = false)
    private boolean mainSw;

    /**
     * Статус 1
     */
    @Column(name = "st_1", nullable = false)
    private boolean st1;

    /**
     * Статус 2
     */
    @Column(name = "st_2", nullable = false)
    private boolean st2;

    /**
     * Статус 3
     */
    @Column(name = "st_3", nullable = false)
    private boolean st3;

    /**
     * Статус 4
     */
    @Column(name = "st_4", nullable = false)
    private boolean st4;

    /**
     * Статус 5
     */
    @Column(name = "st_5", nullable = false)
    private boolean st5;

    /**
     * Статус 6
     */
    @Column(name = "st_6", nullable = false)
    private boolean st6;

    /**
     * Статус 7
     */
    @Column(name = "st_7", nullable = false)
    private boolean st7;

    /**
     * Статус 8
     */
    @Column(name = "st_8", nullable = false)
    private boolean st8;

    /**
     * Датчик двери
     */
    @Column(name = "door_sensor", nullable = false)
    private boolean doorSensor;

    /**
     * Температура 1
     */
    @Column(name = "t1", nullable = false)
    private Float t1;

    /**
     * Температура 2
     */
    @Column(name = "t2", nullable = false)
    private Float t2;

    /**
     * Температура 3
     */
    @Column(name = "t3", nullable = false)
    private Float t3;

    /**
     * Перегрев
     */
    @Column(nullable = false)
    private boolean overheat;

    /**
     * Авария
     */
    @Column(nullable = false)
    private boolean accident;

    /**
     * Автоматический режим
     */
    @Column(name = "auto_mode", nullable = false)
    private boolean autoMode;

    /**
     * Питание включено
     */
    @Column(name = "power_on", nullable = false)
    private boolean powerOn;

    /**
     * Полная фаза
     */
    @Column(name = "full_phase", nullable = false)
    private boolean fullPhase;

    /**
     * Связь с главной записью информации о рекуператоре
     */
    @OneToOne
    @JoinColumn(name = "recuperator_info_id", nullable = false)
    private RecuperatorInfoEntity recuperatorInfo;
}

