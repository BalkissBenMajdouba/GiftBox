package app;

import coffret.*;
import commande.*;
import option.*;
import produit.*;
import tarif.*;

public class Main {
    public static void main(String[] args) {
        Coffret mini = new CoffretBuilder().theme("Gourmand")
                .ajouterProduit(ProduitFactory.creerProduit("gourmand", "chocolats"))
                .ajouterProduit(ProduitFactory.creerProduit("gourmand", "macarons"))
                .build();
        Article coffret = new CoffretBuilder().theme("Anniversaire")
                .ajouterProduit(ProduitFactory.creerProduit("beaute", "parfum"))
                .ajouterCoffret(mini)
                .message("Joyeux anniversaire !")
                .build();
        coffret = new CarteManuscrite(new EmballagePremium(coffret));

        Destinataire soeur = new Destinataire("Sarra");
        Commande c = new Commande(coffret, new PromoEtudiant(),
                new LivraisonExpress(), new Client("Ali"), soeur);
        boolean autorise = true; // RG11
        if (autorise)
            c.abonner(new DestinataireObserver(soeur));

        System.out.println(coffret.getDescription());
        System.out.printf("Total : %.3f DT%n", c.getTotal());
        c.confirmer();
        c.changerStatut(Statut.EXPEDIEE);
        c.changerStatut(Statut.LIVREE);
    }
}