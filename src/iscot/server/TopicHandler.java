package iscot.server;

import iscot.enums.Areas;
import iscot.enums.EventCategory;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.order.HighLevelOrderEvent;
import iscot.events.sensor.SensorEvent;
import java.util.ArrayList;
import java.util.List;

public class TopicHandler implements Runnable {
    private final Areas area;
    private final Topico topico;
    private ModifiedCountdownLatch countdownLatch;
    private final EventCategory categoria;

    public TopicHandler(Areas area, Topico topico,  EventCategory categoria) {
        this.area = area;
        this.topico = topico;
        this.categoria = categoria;
    }

    @Override
    public void run() {
        try {

            while (true) {
                List<ClientHandler> destinatarios = new ArrayList<>();


                Event first = IscoTServer.getFirst(area, topico ,  categoria);


                if (first instanceof SensorEvent) {
                    destinatarios = IscoTServer.getClients(Type.DECIDER, area, topico);

                } else if (first instanceof HighLevelOrderEvent) {
                    destinatarios = IscoTServer.getClients(Type.ACTUATOR, area, topico);
                }

                countdownLatch = new ModifiedCountdownLatch(destinatarios.size());

                //registar ack pendente antes de disponibilizar o evento
                for (ClientHandler destinatario : destinatarios) {
                    destinatario.registerPendingAck(countdownLatch, first.getId());
                    destinatario.addOutgoingEvent(first);
                }
                countdownLatch.await(5000);

                //limpar ack pendentes
                for (ClientHandler destinatario : destinatarios) {
                    destinatario.removePendingAck(first.getId());
                }

                //remover evento apos todas confirmacoes, ou timeout
                IscoTServer.removeFirst(area, topico , categoria);

            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


    }

}

