package commande;

public class ClientObserver implements Observateur {
    private final Client client;

    public ClientObserver(Client client) {
        this.client = client;
    }

    @Override
    public void actualiser(Statut statut) {
        System.out.println("Notification au client " + client.nom() + " : " + statut);
    }
}