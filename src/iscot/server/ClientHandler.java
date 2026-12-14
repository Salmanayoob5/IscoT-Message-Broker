package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.AckEvent;
import iscot.events.Event;
import iscot.events.RegistrationEvent;
import iscot.events.order.HighLevelOrderEvent;
import iscot.events.sensor.SensorEvent;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private Type type;
    private Areas area;
    private int ID;
    private List<Topico> topicos;
    private ObjectOutputStream out;
    private final Queue<Event> outgoingEvents = new LinkedList<>(); //eventos por enviar
    private Thread senderThread;
    private Map<Integer, ModifiedCountdownLatch> pendingAck = new HashMap<>(); //eventos que a confirmacao de rececao esta pendente


    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public Type getType() {
        return type;
    }

    public Areas getArea() {
        return area;
    }

    public List<Topico> getTopicos() {
        return topicos;
    }


    private void sendEvent(Event event) throws IOException {
        out.writeObject(event);
        out.flush();
    }



    public synchronized void registerPendingAck(ModifiedCountdownLatch latch, int id) {
        pendingAck.put(id, latch);
    }

    public synchronized void confirmPendingAck(int id) {
        ModifiedCountdownLatch latch= pendingAck.remove(id);
        if (latch != null) { //evira acks dup
            System.out.println("ACK recebido - Cliente " + ID + " - Evento " + id);
            latch.countdown();
        }
    }

    public synchronized void removePendingAck(int id) {
        pendingAck.remove(id);
        outgoingEvents.removeIf(event -> event.getId() == id);
    }



    public synchronized void addOutgoingEvent(Event e) {
        outgoingEvents.add(e);
        notifyAll();
    }

    public synchronized Event removeOutgoingEvent() throws InterruptedException {
        while(outgoingEvents.isEmpty()){
            wait();
        }
        return outgoingEvents.poll();
    }

    private void sendOutgoingEvents() { //remover fila, enviar cliente
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Event removed = removeOutgoingEvent();
                sendEvent(removed);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            System.err.println("Erro ao enviar evento: " + e.getMessage());

            try {
                socket.close();
            } catch (IOException ex) {
                System.err.println("Erro ao fechar socket: " + ex.getMessage());
            }
        }
    }



    @Override
    public void run() {
        try {
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            out = new ObjectOutputStream(socket.getOutputStream());

            while (true) {
                Object recebido = in.readObject();

                if (ID == 0 && !(recebido instanceof RegistrationEvent)) {
                    throw new IllegalArgumentException("Cliente não registado");
                    }

                if(recebido instanceof RegistrationEvent) {
                    RegistrationEvent event = (RegistrationEvent) recebido;

                    if (ID == 0) {
                        type = event.getType();
                        if(type!= Type.ACTUATOR && type!= Type.DECIDER && type!= Type.SENSOR) {
                            throw new IllegalArgumentException("Tipo de cliente inválido: " + type);
                        }
                        area = event.getArea();
                        topicos = event.getTopicos();
                        ID = IscoTServer.nextClientId();

                        IscoTServer.addClient(this);
                        out.writeObject(ID);
                        out.flush();
                        senderThread = new Thread(() -> sendOutgoingEvents());
                        senderThread.start();
                        System.out.println("Registration recieved " + type + " " + area + " " + topicos + " " + ID);

                    }
                }

                else if(recebido instanceof SensorEvent){
                    SensorEvent event = (SensorEvent) recebido;

                    if (type != Type.SENSOR) {
                        throw new IllegalArgumentException("Apenas sensores podem publicar SensorEvent");
                    }

                    if (event.getArea() != area) {
                        throw new IllegalArgumentException("Área do evento inválida");
                    }

                    if (!topicos.contains(event.getTopico())) {
                        throw new IllegalArgumentException("Tópico do evento inválido");
                    }

                    IscoTServer.addEvent(event, event.getTopico());

                }

                else if(recebido instanceof HighLevelOrderEvent){
                    HighLevelOrderEvent event = (HighLevelOrderEvent) recebido;

                    if (type != Type.DECIDER) {
                        throw new IllegalArgumentException("Apenas decisores podem publicar HighLevelOrderEvent");
                    }

                    if (event.getArea() != area) {
                        throw new IllegalArgumentException("Área do evento inválida");
                    }

                    if (!topicos.contains(event.getTopico())) {
                        throw new IllegalArgumentException("Tópico do evento inválido");
                    }

                    IscoTServer.addEvent(event, event.getTopico());
                }

                else if(recebido instanceof AckEvent){
                    AckEvent event = (AckEvent) recebido;
                    confirmPendingAck(event.getEventId());
                }


                System.out.println("Recebido: " + recebido.getClass().getSimpleName());
            }
        } catch (EOFException e) {
            System.out.println("Client Disconnected");
        } catch (IOException | ClassNotFoundException | IllegalArgumentException e) {
            System.err.println("Erro na comunicação: " + e.getMessage());
        }

        finally {
            IscoTServer.removeClient(this);
            if (senderThread != null) {
                senderThread.interrupt();
            }
            try {
                socket.close();
            }catch (IOException e) {
                System.err.println("Erro ao fechar o socket: " + e.getMessage());
            }
        }
    }
}