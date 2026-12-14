package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.enums.Topico;

public class HumiditySensorEvent extends SensorEvent {
    private final double humidity;

    public HumiditySensorEvent(Areas area, double humidity) {
        super(area);
        if (humidity < 0 || humidity > 100 ||(!Double.isFinite(humidity)))
            throw new IllegalArgumentException("humidity must be between 0 and 100");
        this.humidity = humidity;
    }

    public double getHumidity() {
        return humidity;
    }

    @Override
    public Topico getTopico(){
        return Topico.VENTILACAO;
    }
}
