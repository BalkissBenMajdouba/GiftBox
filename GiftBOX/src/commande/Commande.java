package commande;

import java.util.ArrayList;
import java.util.List;
import produit.Article;
import tarif.*;

public class Commande {
    private final Article article;
    private final PromotionStrategy promo;
    private final LivraisonStrategy livraison;
    private final Client client;
    private final Destinataire destinataire;
    private final List<Observateur> observateurs = new ArrayList<>();
    private Statut statut; // null = non confirmée

    public Commande(Article article, PromotionStrategy promo,
            LivraisonStrategy livraison, Client client,
            Destinataire destinataire) {
        if (article == null || promo == null || livraison == null)
            throw new IllegalArgumentException("Commande invalide");
        this.article = article;
        this.promo = promo;
        this.livraison = livraison;
        this.client = client;
        this.destinataire = destinataire;
        abonner(new ClientObserver(client));
    }

    public void abonner(Observateur o) {
        observateurs.add(o);
    }

    public double getTotal() {
        double sousTotal = article.getSousTotal();
        double options = article.getPrix() - sousTotal;
        double remise = Math.max(0, Math.min(promo.calculerRemise(sousTotal), sousTotal));
        return sousTotal + options - remise + livraison.calculerFrais();
    }

    public void confirmer() {
        if (statut != null)
            throw new IllegalStateException("Déjà confirmée");
        appliquer(Statut.PREPAREE);
    }

    public void changerStatut(Statut nouveau) {
        if (statut == null || nouveau.ordinal() != statut.ordinal() + 1)
            throw new IllegalStateException("Transition interdite");
        appliquer(nouveau);
    }

    private void appliquer(Statut s) {
        statut = s;
        observateurs.forEach(o -> o.actualiser(s));
    }
}