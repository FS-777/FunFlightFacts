package funflightfacts.model;

public class Article {
    private String title;
    private String imageUrl;
    private String excerpt;

    public Article(){

    }
    public Article(String title, String imageUrl, String excerpt){
        title = this.title;

    }

    public String getTitle(){
        return title;
    }

    public void cleanExcerpt(){
        if (excerpt != null) {
            excerpt = excerpt.replaceAll("<[^>]*>", "");
        }
    }
}
