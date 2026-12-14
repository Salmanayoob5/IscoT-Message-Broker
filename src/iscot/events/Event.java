package iscot.events;

import iscot.enums.Areas;
import java.io.Serializable;

public abstract class Event implements Serializable {
    private Areas area;
    private int id;

    public Event(Areas area) {
        if(area==null)
            throw new IllegalArgumentException("Area inválida");
        this.area = area;
    }

    public Areas getArea(){
        return area;
    }

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }
}
