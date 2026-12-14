package iscot.client.atuador;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.enums.Topico;
import iscot.enums.Type;
import iscot.events.AckEvent;
import iscot.events.RegistrationEvent;
import iscot.events.order.AreaVentilationOrderEvent;

public class Ventilator {

	/**
	 * 
	 * @param server address and port
	 * @param roomName: string
	 * @throws IOException 
	 * @throws UnknownHostException 
	 * @throws NumberFormatException 
	 * @throws InterruptedException 
	 * @throws ClassNotFoundException 
	 */

    private static List<String> historico = new ArrayList<>();

    private static void registarAcao(boolean ligado) {
        if(ligado) {
            historico.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))+ " - Ventilador Ligado");
        }
        else{
            historico.add(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))+ " - Ventilador Desligado");
        }
    }

	public static void main(String[] args) throws NumberFormatException, IOException, InterruptedException, ClassNotFoundException {
		if(args.length!=4) {
			System.err.println("Invalid arguments!");
		}
		else {
			// TODO connect to server
            try {
                Socket socket = new Socket(args[0], Integer.parseInt(args[1]));
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream());


                // TODO register with the server
                Areas area = Areas.valueOf(args[2]);
                Type type = Type.valueOf(args[3]);

                RegistrationEvent registrationEvent = new RegistrationEvent(area, type, List.of(Topico.VENTILACAO));
                out.writeObject(registrationEvent);
                out.flush();


                Object ID = in.readObject();
                if(ID instanceof Integer) {
                    Integer idAtribuido = (Integer)ID;
                    System.out.println(idAtribuido);
                }

                JFrame janela = new JFrame("Ventilador em " + area);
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
                VentilatorIcon ventilator = new VentilatorIcon();
                painel.add(ventilator, BorderLayout.CENTER);
                janela.setContentPane(painel);
                janela.setLocation(600, 400);
                janela.setMinimumSize(janela.getSize());

                JTextArea areaHistorico = new JTextArea(5, 25);
                areaHistorico.setEditable(false);
                painel.add(new JScrollPane(areaHistorico), BorderLayout.SOUTH);


                janela.pack();
                janela.setVisible(true);


                while (true) {
                    Object recebido= in.readObject();

                    if(recebido instanceof AreaVentilationOrderEvent){
                        AreaVentilationOrderEvent event = (AreaVentilationOrderEvent) recebido;

                        AckEvent ack = new AckEvent(event.getId());
                        out.writeObject(ack);
                        out.flush();

                        if(event.isOn()){
                            ventilator.setAtivo(true);
                        }
                        else{
                            ventilator.setAtivo(false);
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

                }




            // TODO: receive and handle messages from server
			
			// TODO: for first phase: create an appropriate event hardcoded locally and change the GUI accordingly
		}
	}
}
