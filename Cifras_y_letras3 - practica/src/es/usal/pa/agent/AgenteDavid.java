package es.usal.pa.agent;



import es.usal.pa.cifras.modelo.*;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;
import java.util.*;

public class AgenteDavid extends Agent {

    private List<Integer> numeros;
    private int objetivo;

    @Override
    protected void setup() {
        System.out.println("[DAVID] Agente experto en cifras iniciado.");
        addBehaviour(new BehaviourDavid(this));
    }

    private class BehaviourDavid extends CyclicBehaviour {

        public BehaviourDavid(Agent a) {
            super(a);
        }

        @Override
        public void action() {
            ACLMessage msg = myAgent.receive();
            if (msg != null) {
                if (msg.getContent().equals("INICIAR_RONDA")) {
                    iniciarRonda();
                } else if (msg.getOntology() != null && msg.getOntology().equals("SOLUCION_JUGADOR")) {
                    procesarSolucion(msg);
                }
            } else {
                block();
            }
        }

        private void iniciarRonda() {
            numeros = AuxProblema.generarNumeros();
            objetivo = AuxProblema.generarObjetivo();

            System.out.println("[DAVID] Números: " + numeros);
            System.out.println("[DAVID] Objetivo: " + objetivo);

            // Enviar números y objetivo a los jugadores
            ACLMessage info = new ACLMessage(ACLMessage.INFORM);
            info.setOntology("DATOS_PROBLEMA");
            info.setContent(numeros.toString() + ";" + objetivo);
            info.addReceiver(new AID("jugador1", AID.ISLOCALNAME));
            myAgent.send(info);
            System.out.println("[DAVID] Enviados los datos al jugador.");

            // Esperar 40 segundos antes de terminar la ronda
            try {
                Thread.sleep(40000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // Fin de ronda (David esperará soluciones)
            System.out.println("[DAVID] Fin del tiempo. Esperando soluciones...");
        }

        private void procesarSolucion(ACLMessage msg) {
            try {
                Solucion solucion = (Solucion) msg.getContentObject();
                int resultado = AuxSolucion.calcularResultado(solucion);

                System.out.println("[DAVID] Solución recibida de " + msg.getSender().getLocalName()
                        + " → resultado " + resultado);

                int diferencia = Math.abs(resultado - objetivo);
                String ganador = (diferencia == 0) ? "¡Exacto!" : "Diferencia: " + diferencia;

                ACLMessage respuesta = new ACLMessage(ACLMessage.INFORM);
                respuesta.setOntology("RESULTADO_FINAL");
                respuesta.setContent("Resultado " + resultado + " (" + ganador + ")");
                respuesta.addReceiver(msg.getSender());
                respuesta.addReceiver(new AID("aitor", AID.ISLOCALNAME));
                myAgent.send(respuesta);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

}
