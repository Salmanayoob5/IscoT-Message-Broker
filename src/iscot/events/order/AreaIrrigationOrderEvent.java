package iscot.events.order;

import iscot.enums.Areas;
import iscot.enums.Topico;

public class AreaIrrigationOrderEvent extends HighLevelOrderEvent {
    private final boolean on;
    public AreaIrrigationOrderEvent(Areas area, boolean on ){
        super(area);
        this.on = on;
    }

    public boolean isOn(){
        return on;
    }

    @Override
    public Topico getTopico(){
        return Topico.REGA;
    }
}
