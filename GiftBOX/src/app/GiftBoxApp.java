package app;

import coffret.CoffretBuilder;
import commande.*;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import option.*;
import produit.Article;
import produit.Produit;
import produit.ProduitFactory;
import tarif.*;

/** Interface graphique de GiftBox en 5 écrans. */
public class GiftBoxApp extends Application {
    private static final String[][] CATALOGUE = {
            { "beaute", "parfum" }, { "gourmand", "chocolats" },
            { "gourmand", "macarons" }, { "tech", "ecouteurs" } };

    private static final String[] ETAPES = {
            "Thème", "Produits", "Options", "Livraison", "Récapitulatif" };

    // Styles
    private static final String FOND = "-fx-background-color: #F5F3FF;";
    private static final String CARTE = "-fx-background-color: white; -fx-background-radius: 16;"
            + "-fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(76,29,149,0.12), 16, 0, 0, 4);";
    private static final String BTN_PRIMAIRE = "-fx-background-color: #7C3AED; -fx-text-fill: white;"
            + "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 22; -fx-cursor: hand;";
    private static final String BTN_SECONDAIRE = "-fx-background-color: #EDE9FE; -fx-text-fill: #5B21B6;"
            + "-fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 22; -fx-cursor: hand;";
    private static final String BTN_PRODUIT = "-fx-background-color: white; -fx-text-fill: #4C1D95;"
            + "-fx-border-color: #C4B5FD; -fx-border-radius: 12; -fx-background-radius: 12;"
            + "-fx-padding: 12 18; -fx-cursor: hand;";
    private static final String CHAMP = "-fx-background-radius: 10; -fx-border-radius: 10;"
            + "-fx-border-color: #DDD6FE; -fx-padding: 8 12;";
    private static final String TITRE_ECRAN = "-fx-font-size: 22px; -fx-font-weight: bold;"
            + "-fx-text-fill: #4C1D95;";
    private static final String SOUS_TITRE = "-fx-font-size: 13px; -fx-text-fill: #6B7280;";
    private static final String LABEL_CHAMP = "-fx-font-weight: bold; -fx-text-fill: #374151;";

    private final List<Produit> principal = new ArrayList<>();
    private final List<Produit> mini = new ArrayList<>();
    private Commande commande;
    private Statut statut;
    private int etape = 0;

    private final ComboBox<String> theme = new ComboBox<>();
    private final CheckBox dansMini = new CheckBox("Ajouter dans le mini-coffret");
    private final CheckBox emballage = new CheckBox("Emballage premium (5 DT)");
    private final CheckBox carte = new CheckBox("Carte manuscrite (3 DT)");
    private final CheckBox ruban = new CheckBox("Ruban (2 DT)");
    private final CheckBox surprise = new CheckBox("Effet surprise (4 DT)");
    private final TextField message = new TextField();
    private final ComboBox<String> promo = new ComboBox<>();
    private final ComboBox<String> livraison = new ComboBox<>();
    private final TextField nomClient = new TextField();
    private final TextField nomDestinataire = new TextField();
    private final CheckBox notifier = new CheckBox("Notifier le destinataire");
    private final Label description = new Label();
    private final Label contenu = new Label();
    private final Label prix = new Label();
    private final Label prixCourt = new Label();
    private final Button confirmer = new Button("Confirmer la commande");
    private final Button suivant = new Button("Statut suivant");
    private final Button precedent = new Button("← Précédent");
    private final Button continuer = new Button("Continuer →");
    private final TextArea journal = new TextArea();

    private final List<Node> ecrans = new ArrayList<>();
    private final List<Label> pastilles = new ArrayList<>();
    private final StackPane centre = new StackPane();

    @Override
    public void start(Stage stage) {
        theme.getItems().addAll("Anniversaire", "Mariage", "Fête des mères");
        theme.setValue("Anniversaire");
        promo.getItems().addAll("Aucune", "Étudiant (-10 %)", "Black Friday (-25 %)");
        promo.setValue("Aucune");
        livraison.getItems().addAll("Standard (7 DT)", "Express (12 DT)");
        livraison.setValue("Standard (7 DT)");

        for (ComboBox<String> c : List.of(theme, promo, livraison)) {
            c.setStyle(CHAMP);
            c.setMaxWidth(Double.MAX_VALUE);
        }
        for (TextField t : List.of(message, nomClient, nomDestinataire)) {
            t.setStyle(CHAMP);
        }
        message.setPromptText("Message pour le destinataire");
        nomClient.setPromptText("Votre nom");
        nomDestinataire.setPromptText("Nom du destinataire");

        // Le prix est recalculé à chaque modification (F8)
        for (CheckBox option : List.of(emballage, carte, ruban, surprise)) {
            option.setOnAction(e -> actualiser());
        }
        theme.setOnAction(e -> actualiser());
        promo.setOnAction(e -> actualiser());
        livraison.setOnAction(e -> actualiser());
        message.textProperty().addListener((obs, ancien, nouveau) -> actualiser());

        description.setWrapText(true);
        description.setStyle("-fx-text-fill: #374151; -fx-font-size: 14px;");
        contenu.setWrapText(true);
        contenu.setStyle("-fx-text-fill: #4C1D95; -fx-font-size: 14px;");
        prix.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #4C1D95;");
        prixCourt.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #7C3AED;");
        journal.setEditable(false);
        journal.setPrefRowCount(7);
        journal.setStyle(CHAMP);

        confirmer.setStyle(BTN_PRIMAIRE);
        suivant.setStyle(BTN_SECONDAIRE);
        precedent.setStyle(BTN_SECONDAIRE);
        continuer.setStyle(BTN_PRIMAIRE);

        confirmer.setOnAction(e -> confirmerCommande());
        suivant.setOnAction(e -> avancerStatut());
        suivant.setDisable(true);
        precedent.setOnAction(e -> aller(etape - 1));
        continuer.setOnAction(e -> continuerEtape());

        ecrans.add(construireEcranTheme());
        ecrans.add(construireEcranProduits());
        ecrans.add(construireEcranOptions());
        ecrans.add(construireEcranLivraison());
        ecrans.add(construireEcranRecap());
        centre.getChildren().addAll(ecrans);

        // En-tête : titre + indicateur d'étapes
        Label titre = new Label("🎁 GiftBox");
        titre.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #4C1D95;");
        HBox indicateur = new HBox(8);
        indicateur.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < ETAPES.length; i++) {
            Label p = new Label((i + 1) + "  " + ETAPES[i]);
            pastilles.add(p);
            indicateur.getChildren().add(p);
        }
        VBox entete = new VBox(12, titre, indicateur);
        entete.setPadding(new Insets(20, 24, 8, 24));

        // Pied : total courant + navigation
        Region espace = new Region();
        HBox.setHgrow(espace, Priority.ALWAYS);
        HBox pied = new HBox(12, prixCourt, espace, precedent, continuer);
        pied.setAlignment(Pos.CENTER_LEFT);
        pied.setPadding(new Insets(12, 24, 20, 24));

        ScrollPane defilement = new ScrollPane(centre);
        defilement.setFitToWidth(true);
        defilement.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        BorderPane.setMargin(defilement, new Insets(0, 24, 0, 24));

        BorderPane racine = new BorderPane();
        racine.setStyle(FOND);
        racine.setTop(entete);
        racine.setCenter(defilement);
        racine.setBottom(pied);

        actualiser();
        aller(0);
        stage.setTitle("GiftBox");
        stage.setScene(new Scene(racine, 760, 700));
        stage.show();
    }

    // ---------------------------------------------------------------- Écrans

    /** Écran 1 : choix du thème. */
    private Node construireEcranTheme() {
        VBox boite = carte(
                titreEcran("Pour quelle occasion ?", "Choisissez le thème de votre coffret."),
                etiquette("Thème"), theme);
        return boite;
    }

    /** Écran 2 : sélection des produits. */
    private Node construireEcranProduits() {
        FlowPane produits = new FlowPane(10, 10);
        for (String[] item : CATALOGUE) {
            Produit p = ProduitFactory.creerProduit(item[0], item[1]);
            Button bouton = new Button(p.getDescription() + "\n" + p.getPrix() + " DT");
            bouton.setStyle(BTN_PRODUIT);
            bouton.setOnAction(e -> {
                (dansMini.isSelected() ? mini : principal).add(p);
                actualiser();
            });
            produits.getChildren().add(bouton);
        }

        Button vider = new Button("Vider le coffret");
        vider.setStyle(BTN_SECONDAIRE);
        vider.setOnAction(e -> {
            principal.clear();
            mini.clear();
            actualiser();
        });

        return carte(
                titreEcran("Composez votre coffret", "Cliquez sur un produit pour l'ajouter."),
                produits, dansMini, vider, etiquette("Contenu actuel"), contenu);
    }

    /** Écran 3 : options décoratives et message. */
    private Node construireEcranOptions() {
        for (CheckBox c : List.of(emballage, carte, ruban, surprise)) {
            c.setStyle("-fx-font-size: 14px; -fx-text-fill: #374151;");
        }
        return carte(
                titreEcran("Personnalisez", "Ajoutez des options et un message."),
                etiquette("Options"), new FlowPane(16, 10, emballage, carte, ruban, surprise),
                etiquette("Message"), message);
    }

    /** Écran 4 : promotion, livraison et coordonnées. */
    private Node construireEcranLivraison() {
        return carte(
                titreEcran("Livraison et coordonnées", "Dernière étape avant le récapitulatif."),
                etiquette("Promotion"), promo,
                etiquette("Livraison"), livraison,
                etiquette("Client"), nomClient,
                etiquette("Destinataire"), nomDestinataire, notifier);
    }

    /** Écran 5 : récapitulatif, confirmation et suivi. */
    private Node construireEcranRecap() {
        HBox actions = new HBox(10, confirmer, suivant);
        Button nouvelle = new Button("Nouvelle commande");
        nouvelle.setStyle(BTN_SECONDAIRE);
        nouvelle.setOnAction(e -> reinitialiser());
        actions.getChildren().add(nouvelle);

        return carte(
                titreEcran("Récapitulatif", "Vérifiez votre commande puis confirmez."),
                description, prix, actions,
                etiquette("Notifications"), journal);
    }

    // --------------------------------------------------------------- Helpers

    private VBox carte(Node... noeuds) {
        VBox boite = new VBox(12, noeuds);
        boite.setStyle(CARTE);
        return boite;
    }

    private Label etiquette(String texte) {
        Label l = new Label(texte);
        l.setStyle(LABEL_CHAMP);
        return l;
    }

    private VBox titreEcran(String titre, String sousTitre) {
        Label t = new Label(titre);
        t.setStyle(TITRE_ECRAN);
        Label s = new Label(sousTitre);
        s.setStyle(SOUS_TITRE);
        return new VBox(4, t, s);
    }

    // ------------------------------------------------------------ Navigation

    private void aller(int n) {
        etape = Math.max(0, Math.min(ecrans.size() - 1, n));
        for (int i = 0; i < ecrans.size(); i++) {
            ecrans.get(i).setVisible(i == etape);
            ecrans.get(i).setManaged(i == etape);
            Label p = pastilles.get(i);
            if (i == etape) {
                p.setStyle("-fx-background-color: #7C3AED; -fx-text-fill: white; -fx-font-weight: bold;"
                        + "-fx-background-radius: 20; -fx-padding: 6 14;");
            } else if (i < etape) {
                p.setStyle("-fx-background-color: #DDD6FE; -fx-text-fill: #5B21B6;"
                        + "-fx-background-radius: 20; -fx-padding: 6 14;");
            } else {
                p.setStyle("-fx-background-color: #EDE9FE; -fx-text-fill: #9CA3AF;"
                        + "-fx-background-radius: 20; -fx-padding: 6 14;");
            }
        }
        boolean verrouille = commande != null;
        precedent.setDisable(etape == 0 || verrouille);
        continuer.setVisible(etape < ecrans.size() - 1);
        continuer.setManaged(etape < ecrans.size() - 1);
        actualiser();
    }

    /** Valide l'écran courant avant de passer au suivant. */
    private void continuerEtape() {
        if (etape == 1 && principal.isEmpty() && mini.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Ajoutez au moins un produit.").showAndWait();
            return;
        }
        if (etape == 3 && (nomClient.getText().trim().isEmpty()
                || nomDestinataire.getText().trim().isEmpty())) {
            new Alert(Alert.AlertType.ERROR,
                    "Saisissez votre nom et celui du destinataire.").showAndWait();
            return;
        }
        aller(etape + 1);
    }

    // --------------------------------------------------------------- Logique

    /** Construit le coffret (Builder, Composite) et ajoute les options (Decorator). */
    private Article construireArticle() {
        CoffretBuilder builder = new CoffretBuilder()
                .theme(theme.getValue())
                .message(message.getText().trim());
        principal.forEach(builder::ajouterProduit);

        if (!mini.isEmpty()) {
            CoffretBuilder miniBuilder = new CoffretBuilder().theme("Mini");
            mini.forEach(miniBuilder::ajouterProduit);
            builder.ajouterCoffret(miniBuilder.build());
        }

        Article article = builder.build();
        if (emballage.isSelected()) article = new EmballagePremium(article);
        if (carte.isSelected()) article = new CarteManuscrite(article);
        if (ruban.isSelected()) article = new Ruban(article);
        if (surprise.isSelected()) article = new EffetSurprise(article);
        return article;
    }

    /** Crée une commande avec les stratégies choisies (Strategy). */
    private Commande creerCommande(Article article, Client client, Destinataire destinataire) {
        PromotionStrategy p = switch (promo.getSelectionModel().getSelectedIndex()) {
            case 1 -> new PromoEtudiant();
            case 2 -> new PromoBlackFriday();
            default -> new SansPromo();
        };
        LivraisonStrategy l = livraison.getSelectionModel().getSelectedIndex() == 0
                ? new LivraisonStandard()
                : new LivraisonExpress();
        return new Commande(article, p, l, client, destinataire);
    }

    /** Met à jour la description et le détail du prix. */
    private void actualiser() {
        if (principal.isEmpty() && mini.isEmpty()) {
            contenu.setText("Coffret vide : ajoutez au moins un produit.");
            description.setText("Coffret vide : ajoutez au moins un produit.");
            prix.setText("TOTAL : 0.000 DT");
            prixCourt.setText("Total : 0.000 DT");
            confirmer.setDisable(true);
            return;
        }
        Article article = construireArticle();
        double total = creerCommande(article, new Client(""), new Destinataire("")).getTotal();
        double sousTotal = article.getSousTotal();
        double options = article.getPrix() - sousTotal;
        double frais = livraison.getSelectionModel().getSelectedIndex() == 0
                ? new LivraisonStandard().calculerFrais()
                : new LivraisonExpress().calculerFrais();
        double remise = sousTotal + options + frais - total;

        contenu.setText(article.getDescription());
        description.setText(article.getDescription());
        prix.setText(String.format(
                "Sous-total : %.3f DT%nOptions : %.3f DT%nRemise : %.3f DT%n"
                        + "Livraison : %.3f DT%nTOTAL : %.3f DT",
                sousTotal, options, remise, frais, total));
        prixCourt.setText(String.format("Total : %.3f DT", total));
        confirmer.setDisable(commande != null);
    }

    /** Confirme la commande et inscrit les observateurs (Observer). */
    private void confirmerCommande() {
        String acheteur = nomClient.getText().trim();
        String beneficiaire = nomDestinataire.getText().trim();
        if (acheteur.isEmpty() || beneficiaire.isEmpty()) {
            new Alert(Alert.AlertType.ERROR,
                    "Saisissez votre nom et celui du destinataire.").showAndWait();
            aller(3);
            return;
        }
        Destinataire destinataire = new Destinataire(beneficiaire);
        commande = creerCommande(construireArticle(), new Client(acheteur), destinataire);

        // Observateurs qui affichent les notifications dans la fenêtre
        commande.abonner(s -> journal.appendText(
                "Notification au client " + acheteur + " : " + s + "\n"));
        if (notifier.isSelected()) {
            commande.abonner(new DestinataireObserver(destinataire));
            commande.abonner(s -> journal.appendText(
                    "Notification à " + beneficiaire + " : " + s + "\n"));
        }

        commande.confirmer();
        statut = Statut.PREPAREE;
        for (Node ecran : ecrans.subList(0, 4)) {
            ecran.setDisable(true);
        }
        confirmer.setDisable(true);
        suivant.setDisable(false);
        precedent.setDisable(true);
    }

    /** Passe la commande au statut suivant (RG10). */
    private void avancerStatut() {
        statut = Statut.values()[statut.ordinal() + 1];
        commande.changerStatut(statut);
        suivant.setDisable(statut == Statut.LIVREE);
    }

    /** Remet le formulaire à zéro. */
    private void reinitialiser() {
        commande = null;
        statut = null;
        principal.clear();
        mini.clear();
        for (CheckBox c : List.of(dansMini, emballage, carte, ruban, surprise, notifier)) {
            c.setSelected(false);
        }
        message.clear();
        nomClient.clear();
        nomDestinataire.clear();
        journal.clear();
        theme.setValue("Anniversaire");
        promo.setValue("Aucune");
        livraison.setValue("Standard (7 DT)");
        for (Node ecran : ecrans) {
            ecran.setDisable(false);
        }
        suivant.setDisable(true);
        aller(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}