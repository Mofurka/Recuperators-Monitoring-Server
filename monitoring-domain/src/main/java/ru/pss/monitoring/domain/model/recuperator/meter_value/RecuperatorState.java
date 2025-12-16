package ru.pss.monitoring.domain.model.recuperator.meter_value;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecuperatorState {
    private boolean MAIN_SW;
    private boolean ST_1;
    private boolean ST_2;
    private boolean ST_3;
    private boolean ST_4;
    private boolean ST_5;
    private boolean ST_6;
    private boolean ST_7;
    private boolean ST_8;
    private boolean doorSensor;
    private float t1;
    private float t2;
    private float t3;
    private boolean overheat;
    private boolean accident;
    private boolean autoMode;
    private boolean powerOn;
    private boolean fullPhase;
}

