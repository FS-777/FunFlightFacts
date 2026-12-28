package funflightfacts.model;

import java.util.ArrayList;
import java.util.List;

public class SearchResult {
    private List<Article> pages;

    public SearchResult(){
        pages = new ArrayList<>();
    }

    public Article getFirstArticle(){
        return pages.get(0);
    }

    public void addArticle(Article article){
        pages.add(article);
    }

    public boolean isEmpty() {
        return pages.isEmpty();
    }
}
