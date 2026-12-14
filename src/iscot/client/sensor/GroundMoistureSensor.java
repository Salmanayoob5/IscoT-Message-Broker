package iscot.client.sensor;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.RegistrationEvent;
import iscot.events.sensor.GroundMoistureSensorEvent;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;


public class GroundMoistureSensor {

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

                RegistrationEvent registrationEvent = new RegistrationEvent(area, type, List.of(Topico.REGA));
                out.writeObject(registrationEvent);
                out.flush();

                Object ID = in.readObject();
                if(ID instanceof Integer) {
                    Integer idAtribuido = (Integer)ID;
                    System.out.println(idAtribuido);
                }



                JFrame janela = new JFrame("Humidade do solo em " + area);
                janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                janela.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        try {
                            socket.close();
                        } catch (IOException ex) {
                            System.err.println("Erro ao fechar socket");
                        }
                    }
                });


                // Criar os componentes gráficos
                JPanel painel = new JPanel();
                painel.setLayout(new BorderLayout());
                SensorControl sensorControl = new SensorControl("☀", "Humidade do solo - " + area, "%",
                        0, 100, 1, 50,
                        valor -> {
                            GroundMoistureSensorEvent event = new GroundMoistureSensorEvent(area, valor);
                            try {
                                out.writeObject(event);
                                out.flush();
                            } catch (IOException e) {
                                System.err.println("Erro ao enviar evento: " + e.getMessage());
                            }
                            // TODO handle change in sensor
                            System.out.println("Mudou para: " + event.getArea() + " - " + event.getMoisture() + "%");
                        });
                painel.add(sensorControl, BorderLayout.CENTER);
                janela.setContentPane(painel);
                janela.setLocation(600, 400);
                janela.setMinimumSize(janela.getSize());
                janela.pack();
                janela.setVisible(true);

            } catch (IOException e) {
                System.err.println("Erro ao ligar ao servidor: " + e.getMessage());

            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }

        }
    }

}
