package iscot.events.order;

import iscot.enums.Areas;
import iscot.enums.Topico;

public class AreaVentilationOrderEvent extends HighLevelOrderEvent {
    private final boolean on;
    public AreaVentilationOrderEvent(Areas area, boolean on) {
        super(area);
        this.on = on;
    }

    public boolean isOn() {
        return on;
    }

    @Override
    public Topico getTopico(){
        return Topico.VENTILACAO;
    }
}
