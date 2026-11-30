package option;

import produit.Article;

public class CarteManuscrite extends OptionDecorator {
    public CarteManuscrite(Article article) {
        super(article, "Carte manuscrite", 3.0);
    }
}