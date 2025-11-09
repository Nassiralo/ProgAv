package es.usal.pa.agent;

import jade.core.Agent;
import jade.core.behaviours.Behaviour;
import jade.lang.acl.ACLMessage;
import jade.core.AID;

public class AgenteAitor extends Agent {

    @Override
    protected void setup() {
        System.out.println("[AITOR] Iniciado. ¡Preparando el juego de Cifras!");
        addBehaviour(new BehaviourAitor(this));
    }
}

class BehaviourAitor extends Behaviour {

    private boolean done = false;

    public BehaviourAitor(Agent a) {
        super(a);
    }

    @Override
    public void action() {
        try {
            for (int i = 15; i >= 0; i--) {
                System.out.println("[AITOR] Tiempo restante: " + i + " segundos");
                Thread.sleep(1000);
            }

            // Cuando termina la cuenta atrás, avisa a David y al Jugador
            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.setContent("INICIAR_RONDA");
            msg.addReceiver(new AID("david", AID.ISLOCALNAME));
            msg.addReceiver(new AID("jugador1", AID.ISLOCALNAME));
            myAgent.send(msg);
            System.out.println("[AITOR] 🔔 Nueva ronda iniciada.");
            done = true;

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean done() {
        return done;
    }
}
