package es.usal.pa.agent;

import es.usal.pa.cifras.modelo.*;
import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;
import java.util.*;

public class AgenteJugador extends Agent {

    @Override
    protected void setup() {
        System.out.println("[JUGADOR] Iniciado. Esperando el reto...");
        addBehaviour(new BehaviourJugador(this));
    }

    private class BehaviourJugador extends CyclicBehaviour {

        public BehaviourJugador(Agent a) {
            super(a);
        }

        @Override
        public void action() {
            ACLMessage msg = myAgent.receive();
            if (msg != null && msg.getOntology() != null && msg.getOntology().equals("DATOS_PROBLEMA")) {
                procesarProblema(msg);
            } else if (msg != null && msg.getOntology() != null && msg.getOntology().equals("RESULTADO_FINAL")) {
                System.out.println("[JUGADOR] " + msg.getContent());
            } else {
                block();
            }
        }

        private void procesarProblema(ACLMessage msg) {
            try {
                String[] partes = msg.getContent().split(";");
                String[] nums = partes[0].replace("[", "").replace("]", "").split(",");
                int objetivo = Integer.parseInt(partes[1].trim());

                List<Integer> numeros = new ArrayList<>();
                for (String n : nums)
                    numeros.add(Integer.parseInt(n.trim()));

                System.out.println("[JUGADOR] Recibido: " + numeros + " → Objetivo: " + objetivo);

                // Crear una solución sencilla (ejemplo: sumar todos)
                Solucion solucion = new Solucion();
                for (int i = 0; i < numeros.size() - 1; i++) {
                    Operacion op = new Operacion(numeros.get(i), numeros.get(i + 1), '+');
                    solucion.addOpereacion(op);
                }

                ACLMessage respuesta = new ACLMessage(ACLMessage.INFORM);
                respuesta.setOntology("SOLUCION_JUGADOR");
                respuesta.addReceiver(new AID("david", AID.ISLOCALNAME));
                respuesta.setContentObject(solucion);
                myAgent.send(respuesta);
                System.out.println("[JUGADOR] Solución enviada.");

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
