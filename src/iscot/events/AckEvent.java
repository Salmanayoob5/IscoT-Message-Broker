package iscot.events;


import java.io.Serializable;

public class AckEvent implements Serializable {
    private final int eventId;

    public AckEvent(int eventId) {
        this.eventId = eventId;
    }

    public int getEventId() {
        return eventId;
    }

}
