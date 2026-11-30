package commande;

public class DestinataireObserver implements Observateur {
    private final Destinataire destinataire;

    public DestinataireObserver(Destinataire destinataire) {
        this.destinataire = destinataire;
    }

    @Override
    public void actualiser(Statut statut) {
        System.out.println("Notification à " + destinataire.nom() + " : " + statut);
    }
}