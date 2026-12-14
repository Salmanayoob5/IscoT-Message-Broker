package iscot.client.atuador;

import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.AckEvent;
import iscot.events.RegistrationEvent;
import iscot.events.order.AreaLightingOrderEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.Socket;
import java.time.LocalTime;
import java.util.ArrayList;

public class Light {

private static List <String> historico = new ArrayList<>();

private static void registarAcao(boolean ligado) {
    if(ligado) {
        historico.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))+ " - Luz Ligada");
    }
    else{
        historico.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))+ " - Luz Desligada");
    }
}


    public static void main(String[] args) throws InterruptedException, IOException {
        if (args.length != 4) {
            System.err.println("Invalid arguments!");
        } else {

            try {
                // TODO connect to server
                Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

                // TODO register with the server
                Areas area = Areas.valueOf(args[2]);
                Type type = Type.valueOf(args[3]);

                RegistrationEvent registrationEvent = new RegistrationEvent(area, type , List.of(Topico.LUZ));
                out.writeObject(registrationEvent);
                out.flush();


                Object ID = in.readObject();
                if(ID instanceof Integer) {
                    Integer idAtribuido = (Integer)ID;
                    System.out.println(idAtribuido);
                }


                LightIcon lampada = new LightIcon();

                JFrame frame = new JFrame("Light");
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

                JPanel panel = new JPanel();
                panel.setLayout(new BorderLayout());
                panel.add(lampada, BorderLayout.CENTER);
                frame.setContentPane(panel);

                JTextArea areaHistorico = new JTextArea(5, 25);
                areaHistorico.setEditable(false);
                panel.add(new JScrollPane(areaHistorico), BorderLayout.SOUTH);


                frame.pack();
                frame.setVisible(true);




                while (true) {
                    Object recebido= in.readObject();

                    if(recebido instanceof AreaLightingOrderEvent){
                        AreaLightingOrderEvent event = (AreaLightingOrderEvent) recebido;

                        AckEvent ack = new AckEvent(event.getId());
                        out.writeObject(ack);
                        out.flush();

                        if(event.isOn()){
                            lampada.setAtivo(true);
                        }
                        else{
                            lampada.setAtivo(false);
                        }
                        registarAcao(event.isOn());

                        String action = historico.get(historico.size() - 1);

                        SwingUtilities.invokeLater(() -> {
                            areaHistorico.append(action + "\n");
                        });

                        System.out.println(historico);
                    }
                }


        } catch (IOException e) {
            System.err.println("Erro ao ligar ao servidor: " + e.getMessage());

        } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }


        }
    }
}
