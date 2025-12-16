package ru.pss.monitoring.adapters.persistence.mapper;

import org.springframework.stereotype.Component;
import ru.pss.monitoring.domain.model.entities.RecuperatorStateEntity;
import ru.pss.monitoring.domain.model.recuperator.meter_value.RecuperatorState;

@Component
public class RecuperatorStateMapper {
    public RecuperatorStateEntity toEntity(RecuperatorState rs) {
        var entity = RecuperatorStateEntity.builder()
                .mainSw(rs.isMAIN_SW())
                .st1(rs.isST_1())
                .st2(rs.isST_2())
                .st3(rs.isST_3())
                .st4(rs.isST_4())
                .st5(rs.isST_5())
                .st6(rs.isST_6())
                .st7(rs.isST_7())
                .st8(rs.isST_8())
                .accident(rs.isAccident())
                .autoMode(rs.isAutoMode())
                .doorSensor(rs.isDoorSensor())
                .t1(rs.getT1())
                .t2(rs.getT2())
                .t3(rs.getT3())
                .powerOn(rs.isPowerOn())
                .overheat(rs.isOverheat())
                .fullPhase(rs.isFullPhase());

        return entity.build();
    }

    public void updateEntity(RecuperatorStateEntity existing, RecuperatorState newData) {
        existing.setMainSw(newData.isMAIN_SW());
        existing.setSt1(newData.isST_1());
        existing.setSt2(newData.isST_2());
        existing.setSt3(newData.isST_3());
        existing.setSt4(newData.isST_4());
        existing.setSt5(newData.isST_5());
        existing.setSt6(newData.isST_6());
        existing.setSt7(newData.isST_7());
        existing.setSt8(newData.isST_8());
        existing.setAccident(newData.isAccident());
        existing.setAutoMode(newData.isAutoMode());
        existing.setDoorSensor(newData.isDoorSensor());
        existing.setT1(newData.getT1());
        existing.setT2(newData.getT2());
        existing.setT3(newData.getT3());
        existing.setPowerOn(newData.isPowerOn());
        existing.setOverheat(newData.isOverheat());
        existing.setFullPhase(newData.isFullPhase());
    }
}


