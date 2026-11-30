package option;

import produit.Article;

public class EmballagePremium extends OptionDecorator {
    public EmballagePremium(Article a) {
        super(a, "Emballage premium", 5.0);
    }
}