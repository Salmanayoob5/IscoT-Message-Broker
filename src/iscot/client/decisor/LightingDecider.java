package iscot.client.decisor;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.AckEvent;
import iscot.events.RegistrationEvent;
import iscot.events.order.AreaLightingOrderEvent;
import iscot.events.sensor.LightSensorEvent;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;


public class LightingDecider {

    public static void main(String[] args) throws NumberFormatException, InterruptedException, IOException {
        if(args.length!=4) {
            System.err.println("Invalid arguments!");
        }
        else {
            try {


                // TODO connect to the server

                Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());


                // TODO register with the server
                Areas area = Areas.valueOf(args[2]);
                Type type = Type.valueOf(args[3]);

                RegistrationEvent registrationEvent = new RegistrationEvent(area, type, List.of(Topico.LUZ));
                out.writeObject(registrationEvent);
                out.flush();

                Object ID = in.readObject();
                if(ID instanceof Integer) {
                    Integer idAtribuido = (Integer)ID;
                    System.out.println(idAtribuido);
                }

                while (true){
                    Object recebido = in.readObject();

                    if (recebido instanceof LightSensorEvent) {
                        LightSensorEvent event = (LightSensorEvent) recebido;

                        AckEvent ack = new AckEvent(event.getId());
                        out.writeObject(ack);
                        out.flush();

                        System.out.println("Luminosidade recebida: " + event.getLuz() + " lux");
                        AreaLightingOrderEvent ordem;

                        if(event.getLuz()<500) {
                            ordem = new AreaLightingOrderEvent(event.getArea(), true);

                        }
                        else {
                            ordem = new AreaLightingOrderEvent(event.getArea(), false);
                        }

                        out.writeObject(ordem);
                        out.flush();
                    }

                    System.out.println("Recebido: " + recebido.getClass().getSimpleName());
                }


            } catch (IOException e) {
                System.err.println("Erro ao ligar ao servidor: " + e.getMessage());

            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }

        }
    }
}
