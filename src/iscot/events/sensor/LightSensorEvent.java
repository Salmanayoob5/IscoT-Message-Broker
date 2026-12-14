package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.enums.Topico;

public class LightSensorEvent extends SensorEvent {
    private final int luz;

    public LightSensorEvent(Areas area, int luz) {
        super(area);
        if(luz <0)
            throw new IllegalArgumentException("Invalid luz value");
        this.luz = luz;
    }

    public int getLuz() {
        return luz;
    }
    @Override
    public Topico getTopico(){
        return Topico.LUZ;
    }
}
