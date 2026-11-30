package coffret;

import java.util.ArrayList;
import java.util.List;
import produit.Article;

public class CoffretBuilder {
    private String theme;
    private String message = "";
    private final List<Article> articles = new ArrayList<>();

    public CoffretBuilder theme(String t) {
        theme = t;
        return this;
    }

    public CoffretBuilder message(String m) {
        message = m;
        return this;
    }

    public CoffretBuilder ajouterProduit(Article p) {
        articles.add(p);
        return this;
    }

    public CoffretBuilder ajouterCoffret(Coffret c) {
        articles.add(c);
        return this;
    }

    public Coffret build() {
        if (theme == null || theme.isBlank())
            throw new IllegalStateException("Thème obligatoire");
        if (articles.isEmpty())
            throw new IllegalStateException("Coffret vide");
        return new Coffret(theme, message, articles);
    }
}