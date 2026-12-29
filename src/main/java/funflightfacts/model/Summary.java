/**
 * Model class of the summary of a Wikipedia article.
 * Contains the title and extract.
 * Used by the controller to display short information.
 */

package funflightfacts.model;
public class Summary {
    String title;
    String extract;

    /**
     * Getter for the first sentence of the extract.
     * @return Returns all text before the first punctuation mark.
     */
    public String getExtractCompact(){
        if (extract == null) return "";
        return extract.substring(0, extract.indexOf(".")+1);
    }

    public void setExtractToCompact(){
        extract = getExtractCompact();
    }
}
