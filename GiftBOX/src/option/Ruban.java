package option;

import produit.Article;

public class Ruban extends OptionDecorator {
    public Ruban(Article article) {
        super(article, "Ruban", 2.0);
    }
}