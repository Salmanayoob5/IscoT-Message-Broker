package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.enums.Topico;

public class TemperatureSensorEvent extends SensorEvent {
    private final double temperature;
    public TemperatureSensorEvent(Areas area,  double temperature) {
        super(area);

        if(!Double.isFinite(temperature))
            throw new IllegalArgumentException("Invalid temperature value");
        this.temperature = temperature;
    }

    public double getTemperature() {
        return temperature;
    }

    @Override
    public Topico getTopico(){
        return Topico.TEMPERATURA;
    }
}
