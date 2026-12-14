package iscot.events.order;

import iscot.enums.Areas;
import iscot.enums.Topico;

public class AreaLightingOrderEvent extends HighLevelOrderEvent {
    private final boolean on;
    public AreaLightingOrderEvent(Areas area, boolean on) {
        super(area);
        this.on = on;
    }

    public boolean isOn() {
        return on;
    }

    @Override
    public Topico getTopico(){
        return Topico.LUZ;
    }
}
