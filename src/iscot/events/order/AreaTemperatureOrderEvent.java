package iscot.events.order;

import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Topico;

public class AreaTemperatureOrderEvent extends HighLevelOrderEvent {
    private final double temperature;
    private final AirConditioningMode mode;
    public AreaTemperatureOrderEvent(Areas area,  double temperature, AirConditioningMode mode) {
        super(area);

        if (!Double.isFinite(temperature))
            throw new IllegalArgumentException("temperatura inválida");
        this.temperature = temperature;

        if(mode == null)
            throw new IllegalArgumentException("valor inválido");
        this.mode = mode;
    }

    public double getTemperature() {
        return temperature;
    }

    public AirConditioningMode getMode() {
        return mode;
    }

    @Override
    public Topico getTopico(){
        return Topico.TEMPERATURA;
    }
}
