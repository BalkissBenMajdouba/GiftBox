package coffret;

import java.util.List;
import produit.Article;

public class Coffret implements Article {
    private final String theme, message;
    private final List<Article> articles;

    Coffret(String theme, String message, List<Article> articles) {
        this.theme = theme;
        this.message = message;
        this.articles = List.copyOf(articles);
    }

    @Override
    public double getPrix() {
        return articles.stream().mapToDouble(Article::getPrix).sum();
    }

    @Override
    public double getSousTotal() {
        return articles.stream().mapToDouble(Article::getSousTotal).sum();
    }

    @Override
    public String getDescription() {
        StringBuilder s = new StringBuilder("Coffret " + theme + " [ ");
        for (Article a : articles)
            s.append(a.getDescription()).append("; ");
        if (!message.isBlank())
            s.append("message : ").append(message);
        return s.append("]").toString();
    }
}