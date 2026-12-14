package iscot.events;

import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.enums.Type;

import java.util.List;

public class RegistrationEvent extends Event {
    private final Type type;
    private List<Topico> topicos;

    public RegistrationEvent(Areas area, Type type,  List<Topico> topicos) {
        super(area);

        if(type == null)
            throw new IllegalArgumentException("Invalid type");
        this.type = type;

        if(topicos == null)
            throw new IllegalArgumentException("Invalid topics");
        this.topicos = topicos;
    }

    public Type getType() {
        return type;
    }

    public List<Topico> getTopicos() {
        return topicos;
    }


}
