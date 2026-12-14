package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.enums.Topico;

public class GroundMoistureSensorEvent  extends SensorEvent {
    private final double moisture;

    public GroundMoistureSensorEvent(Areas area, double moisture) {
        super(area);
        if (moisture < 0 || moisture > 100 || !Double.isFinite(moisture))
            throw new IllegalArgumentException("Invalid moisture value");
        this.moisture = moisture;
    }

    public double getMoisture() {
        return moisture;
    }

    @Override
    public Topico getTopico(){
        return Topico.REGA;
    }
}
