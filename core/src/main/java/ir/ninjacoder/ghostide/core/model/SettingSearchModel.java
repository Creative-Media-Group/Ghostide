/**
 * Comment by ghost ide
 * @author: Ninjacoder
 */
package ir.ninjacoder.ghostide.core.model;

public class SettingSearchModel {

    private String viewId;

    private String title;

    private String description;

    private String keywords;

    public SettingSearchModel(String viewId, String title, String description, String keywords) {
        this.viewId = viewId;
        this.title = title;
        this.description = description;
        this.keywords = keywords;
    }

    public String getViewId() {
        return viewId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getKeywords() {
        return keywords;
    }

    public boolean matches(String query) {
        String q = query.toLowerCase();
        return title.toLowerCase().contains(q) || description.toLowerCase().contains(q) || keywords.toLowerCase().contains(q);
    }
}
