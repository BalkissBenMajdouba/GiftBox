package option;

import produit.Article;

public abstract class OptionDecorator implements Article {
    private final Article article;
    private final String nom;
    private final double prixOption;

    protected OptionDecorator(Article article, String nom, double prixOption) {
        this.article = article;
        this.nom = nom;
        this.prixOption = prixOption;
    }

    @Override
    public double getPrix() {
        return article.getPrix() + prixOption;
    }

    @Override
    public double getSousTotal() {
        return article.getSousTotal();
    }

    @Override
    public String getDescription() {
        return article.getDescription() + " + " + nom;
    }
}