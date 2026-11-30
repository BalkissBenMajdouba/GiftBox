package app;

import coffret.Coffret;
import coffret.CoffretBuilder;
import commande.*;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import option.*;
import produit.Article;
import produit.Produit;
import produit.ProduitFactory;
import tarif.*;

/** Menu console de GiftBox. */
public class Menu {
    private static final Scanner SC = new Scanner(System.in);
    private static final String[] THEMES = {
            "Anniversaire", "Mariage", "Fête des mères" };
    private static final String[][] CATALOGUE = {
            { "beaute", "parfum" }, { "gourmand", "chocolats" },
            { "gourmand", "macarons" }, { "tech", "ecouteurs" } };

    public static void main(String[] args) {
        System.out.println("=== GiftBox ===");
        String theme = THEMES[choisir("Choisissez un thème", THEMES)];
        Coffret coffret = composer(theme, true);
        Article article = ajouterOptions(coffret);
        commander(article);
    }

    /** Compose un coffret principal ou un mini-coffret. */
    private static Coffret composer(String theme, boolean principal) {
        CoffretBuilder builder = new CoffretBuilder().theme(theme);
        double sousTotal = 0;
        int nbArticles = 0;
        int n = CATALOGUE.length;

        String[] choix = new String[n + 2];
        for (int i = 0; i < n; i++) {
            Produit p = ProduitFactory.creerProduit(CATALOGUE[i][0], CATALOGUE[i][1]);
            choix[i] = p.getDescription() + " (" + p.getPrix() + " DT)";
        }
        choix[n] = "Ajouter un mini-coffret";
        choix[n + 1] = "Terminer ce coffret";

        while (true) {
            int c = choisir("Coffret " + theme, choix);

            if (c < n) {
                Produit p = ProduitFactory.creerProduit(CATALOGUE[c][0], CATALOGUE[c][1]);
                builder.ajouterProduit(p);
                sousTotal += p.getPrix();
                nbArticles++;
            } else if (c == n) {
                Coffret mini = composer("Mini", false);
                builder.ajouterCoffret(mini);
                sousTotal += mini.getPrix();
                nbArticles++;
            } else if (nbArticles == 0) {
                System.out.println("Erreur : un coffret ne peut pas être vide.");
                continue;
            } else {
                if (principal) {
                    System.out.print("Message pour le destinataire : ");
                    builder.message(SC.nextLine().trim());
                }
                return builder.build();
            }
            System.out.printf("Sous-total de ce coffret : %.3f DT%n", sousTotal);
        }
    }

    /** Ajoute les options payantes, chacune une seule fois (RG4). */
    private static Article ajouterOptions(Article article) {
        String[] options = {
                "Emballage premium (5 DT)", "Carte manuscrite (3 DT)",
                "Ruban (2 DT)", "Effet surprise (4 DT)", "Terminer les options" };
        Set<Integer> dejaChoisies = new HashSet<>();

        while (true) {
            int c = choisir("Options", options);
            if (c == options.length - 1) {
                return article;
            }
            if (!dejaChoisies.add(c)) {
                System.out.println("Erreur : option déjà ajoutée.");
                continue;
            }
            article = switch (c) {
                case 0 -> new EmballagePremium(article);
                case 1 -> new CarteManuscrite(article);
                case 2 -> new Ruban(article);
                default -> new EffetSurprise(article);
            };
            System.out.printf("Prix actuel : %.3f DT%n", article.getPrix());
        }
    }

    /** Choix des tarifs, confirmation et suivi de la commande. */
    private static void commander(Article article) {
        int p = choisir("Promotion", new String[] {
                "Aucune", "Étudiant (-10 %)", "Black Friday (-25 %)" });
        PromotionStrategy promo = switch (p) {
            case 1 -> new PromoEtudiant();
            case 2 -> new PromoBlackFriday();
            default -> new SansPromo();
        };

        int l = choisir("Livraison", new String[] {
                "Standard (7 DT)", "Express (12 DT)" });
        LivraisonStrategy livraison = l == 0
                ? new LivraisonStandard()
                : new LivraisonExpress();

        Client client = new Client(lireTexte("Votre nom : "));
        Destinataire destinataire = new Destinataire(lireTexte("Nom du destinataire : "));
        Commande commande = new Commande(
                article, promo, livraison, client, destinataire);

        if (choisir("Notifier le destinataire ?",
                new String[] { "Oui", "Non" }) == 0) {
            commande.abonner(new DestinataireObserver(destinataire));
        }

        double sousTotal = article.getSousTotal();
        double options = article.getPrix() - sousTotal;
        double frais = livraison.calculerFrais();
        double total = commande.getTotal();

        System.out.println("\n=== Récapitulatif ===");
        System.out.println(article.getDescription());
        System.out.printf("Sous-total : %.3f DT%n", sousTotal);
        System.out.printf("Options    : %.3f DT%n", options);
        System.out.printf("Remise     : %.3f DT%n",
                sousTotal + options + frais - total);
        System.out.printf("Livraison  : %.3f DT%n", frais);
        System.out.printf("TOTAL      : %.3f DT%n", total);

        if (choisir("Confirmer la commande ?",
                new String[] { "Oui", "Non" }) == 1) {
            System.out.println("Commande annulée.");
            return;
        }
        commande.confirmer();
        attendre("Appuyez sur Entrée pour expédier...");
        commande.changerStatut(Statut.EXPEDIEE);
        attendre("Appuyez sur Entrée pour livrer...");
        commande.changerStatut(Statut.LIVREE);
        System.out.println("Merci d'avoir utilisé GiftBox !");
    }

    /** Lit un texte non vide. */
    private static String lireTexte(String question) {
        while (true) {
            System.out.print(question);
            String texte = SC.nextLine().trim();
            if (!texte.isEmpty()) {
                return texte;
            }
            System.out.println("Ce champ est obligatoire.");
        }
    }

    /** Attend que l'utilisateur appuie sur Entrée. */
    private static void attendre(String message) {
        System.out.print(message);
        SC.nextLine();
    }

    /** Affiche les choix et retourne l'indice choisi (à partir de 0). */
    private static int choisir(String titre, String[] choix) {
        while (true) {
            System.out.println("\n--- " + titre + " ---");
            for (int i = 0; i < choix.length; i++) {
                System.out.println((i + 1) + ". " + choix[i]);
            }
            System.out.print("Votre choix : ");
            try {
                int n = Integer.parseInt(SC.nextLine().trim());
                if (n >= 1 && n <= choix.length) {
                    return n - 1;
                }
            } catch (NumberFormatException e) {
                // saisie non numérique : message ci-dessous
            }
            System.out.println("Choix invalide, réessayez.");
        }
    }
}