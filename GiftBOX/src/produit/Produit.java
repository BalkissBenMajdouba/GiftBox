package produit;

public abstract class Produit implements Article {
    private final String nom;
    private final double prix;

    protected Produit(String nom, double prix) {
        this.nom = nom;
        this.prix = prix;
    }

    @Override
    public double getPrix() {
        return prix;
    }

    @Override
    public double getSousTotal() {
        return prix;
    }

    @Override
    public String getDescription() {
        return nom;
    }
}