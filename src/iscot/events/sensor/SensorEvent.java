package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.events.Event;

public abstract class SensorEvent extends Event {

    public SensorEvent(Areas area) {
        super(area);
    }

    public abstract Topico getTopico();
}
