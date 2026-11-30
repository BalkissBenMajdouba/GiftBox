package option;

import produit.Article;

public class EffetSurprise extends OptionDecorator {
    public EffetSurprise(Article article) {
        super(article, "Effet surprise", 4.0);
    }
}