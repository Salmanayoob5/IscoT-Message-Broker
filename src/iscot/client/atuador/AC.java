
package iscot.client.atuador;

import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.AckEvent;
import iscot.events.RegistrationEvent;
import iscot.events.order.AreaTemperatureOrderEvent;
import iscot.events.order.AreaVentilationOrderEvent;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AC {

    private static List<String> historico = new ArrayList<>();

    private static void registarAcao(AirConditioningMode modo, double temperatura) {
        String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

        if (modo == AirConditioningMode.Desligado) {
            historico.add(hora + " - Desligado");
        }
        else if (modo == AirConditioningMode.Ventilação) {
            historico.add(hora + " - Ventilação");
        }

        else {
            historico.add(hora + " - " + modo + " - " + temperatura + " °C");
        }
    }

    public static void main(String[] args) throws InterruptedException, IOException {
        if (args.length != 4) {
            System.err.println("Invalid arguments!");
        } else {
            // TODO connect to server
            try {
                Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());


                // TODO register with the server
                Areas area = Areas.valueOf(args[2]);
                Type type = Type.valueOf(args[3]);

                RegistrationEvent registrationEvent = new RegistrationEvent(area, type, List.of(Topico.TEMPERATURA, Topico.VENTILACAO));
                out.writeObject(registrationEvent);
                out.flush();

                Object ID = in.readObject();
                if(ID instanceof Integer) {
                    Integer idAtribuido = (Integer)ID;
                    System.out.println(idAtribuido);
                }


                ACIcon acIcon = new ACIcon();

                JFrame frame = new JFrame("AC em " + area);
                frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                frame.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        try {
                            socket.close();
                        } catch (IOException ex) {
                            System.err.println("Erro ao fechar socket");
                        }
                    }
                });

                JPanel panel = new JPanel(new BorderLayout());
                panel.add(acIcon, BorderLayout.CENTER);

                JTextArea areaHistorico = new JTextArea(3, 25);
                areaHistorico.setEditable(false);
                panel.add(new JScrollPane(areaHistorico), BorderLayout.SOUTH);

                frame.setContentPane(panel);
                frame.pack();
                frame.setVisible(true);

                while (true) {
                    Object recebido= in.readObject();

                    if(recebido instanceof AreaTemperatureOrderEvent){
                        AreaTemperatureOrderEvent event = (AreaTemperatureOrderEvent) recebido;

                        AckEvent ack = new AckEvent(event.getId());
                        out.writeObject(ack);
                        out.flush();

                        SwingUtilities.invokeLater(() -> {
                            acIcon.setModo(event.getMode());
                            acIcon.setTemperatura(event.getTemperature());

                            registarAcao(event.getMode(), event.getTemperature());

                            String action = historico.get(historico.size() - 1);
                            areaHistorico.append(action + "\n");

                            System.out.println(historico);
                        });
                    }

                    else if (recebido instanceof AreaVentilationOrderEvent) {
                        AreaVentilationOrderEvent event = (AreaVentilationOrderEvent) recebido;

                        AckEvent ack = new AckEvent(event.getId());
                        out.writeObject(ack);
                        out.flush();

                        SwingUtilities.invokeLater(() -> {

                            if (acIcon.getModo() != AirConditioningMode.Frio && acIcon.getModo() != AirConditioningMode.Aquecimento) {

                                if (event.isOn()) {
                                    acIcon.setModo(AirConditioningMode.Ventilação);
                                }


                                else {
                                    acIcon.setModo(AirConditioningMode.Desligado);
                                }

                                registarAcao(acIcon.getModo(), acIcon.getTemperatura());

                                String action = historico.get(historico.size() - 1);
                                areaHistorico.append(action + "\n");

                                System.out.println(historico);
                            }
                        });
                    }
                }

            }catch (IOException e) {
                System.err.println("Erro ao ligar ao servidor: " + e.getMessage());

            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
