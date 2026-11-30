package produit;

import java.util.Map;

public class ProduitFactory {
    private static final Map<String, Double> CATALOGUE = Map.of(
            "beaute:parfum", 30.0,
            "gourmand:chocolats", 12.0,
            "gourmand:macarons", 10.0,
            "tech:ecouteurs", 35.0);

    public static Produit creerProduit(String categorie, String nom) {
        Double prix = CATALOGUE.get(categorie + ":" + nom);
        if (prix == null)
            throw new IllegalArgumentException("Produit inexistant : " + nom);
        return switch (categorie) {
            case "beaute" -> new ProduitBeaute(nom, prix);
            case "gourmand" -> new ProduitGourmand(nom, prix);
            case "tech" -> new ProduitTech(nom, prix);
            default -> throw new IllegalArgumentException("Catégorie inconnue");
        };
    }
}