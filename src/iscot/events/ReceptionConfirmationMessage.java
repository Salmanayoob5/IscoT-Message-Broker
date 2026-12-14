package iscot.events;

import java.io.Serializable;

public class ReceptionConfirmationMessage implements Serializable {
    private final Event event; //    event: "evento-recebido"
    private final int deviceId; //    deviceId: "id-do-cliente-atuador",
    private final String status; //    status: "OK"/"NOK"

    public ReceptionConfirmationMessage(Event event, int deviceId, String status) {
        this.event = event;
        this.deviceId = deviceId;
        this.status = status;
    }



}
