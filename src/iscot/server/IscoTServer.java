package iscot.server;

import iscot.enums.Areas;
import iscot.enums.EventCategory;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.order.HighLevelOrderEvent;
import iscot.events.sensor.SensorEvent;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

public class IscoTServer {

    private static List<ClientHandler> clients = new ArrayList<>();
    private static int clientId= 0;
    private static int eventId = 0;


    public static synchronized void addClient(ClientHandler client) {
        clients.add(client);
        System.out.println("Clientes ligados " + clients.size());
    }

    public static synchronized void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("Clientes ligados " + clients.size());
    }

    public static synchronized List<ClientHandler> getClients(Type type, Areas area, Topico topico) {
        List<ClientHandler> clientEncontrado = new ArrayList<>();
        for (ClientHandler client : clients) {
            if (area == client.getArea() && type == client.getType() && client.getTopicos().contains(topico)) {
                clientEncontrado.add(client);
                System.out.println("Cliente encontrado");
            }
        }
        return clientEncontrado;
    }


    //id cliente
    public static synchronized int nextClientId() {
        clientId++;
        return clientId;
    }


    //id do evento
    public static synchronized int nextEventId() {
        eventId++;
        return eventId;
    }

    private static Map<String, Queue<Event>> filas = new HashMap<>(); // Cada combinação de área , tópico e categoria possui uma fila FIFO.

    public static synchronized void addEvent(Event event, Topico topico) {

        EventCategory categoria;

        if (event instanceof SensorEvent) {
            categoria = EventCategory.SENSOR;
        } else if (event instanceof HighLevelOrderEvent) {
            categoria = EventCategory.HIGHLEVEL;
        } else {
            throw new IllegalArgumentException("Categoria inválida");
        }

        String chave = event.getArea() + " - " + topico + " - " + categoria;
        Queue<Event> fila = filas.get(chave);  //procura fila correspondemte

        if (fila == null) {
            fila = new LinkedList<>();  //nova filae thread responsavel pela sua gestao
            filas.put(chave, fila);

            TopicHandler topicHandler = new TopicHandler(event.getArea(), topico , categoria);
            Thread thread = new Thread(topicHandler);
            thread.start();
        }

        int id= nextEventId();
        event.setId(id);

        fila.add(event);
        IscoTServer.class.notifyAll(); //ststaic pertence a classe

    }

    public static synchronized Event getFirst(Areas area, Topico topico, EventCategory categoria) throws InterruptedException {
        String chave = area + " - " + topico + " - " + categoria;
        Queue<Event> fila = filas.get(chave);

        while (fila == null || fila.isEmpty()) {
            IscoTServer.class.wait();
            fila = filas.get(chave);
        }

        return fila.peek();
    }

    public static synchronized Event removeFirst(Areas area, Topico topico , EventCategory categoria)  {
        String chave = area + " - " + topico + " - " + categoria;
        Queue<Event> fila = filas.get(chave);

        return fila.poll();
    }



    public static void main(String[] args) {

        try (ServerSocket serverSocket = new ServerSocket(12345)) {

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client Connected");

                ClientHandler clientHandler = new ClientHandler(socket);
                Thread thread = new Thread(clientHandler);
                thread.start();
            }

        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }
}
