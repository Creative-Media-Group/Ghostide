package lsp4custom.com.ninjacoder.customhtmllsp;

public class CssSelect {
    private final String name;
    private final String markdownDoc;

    public CssSelect(String name, String markdownDoc) {
        this.name = name;
        this.markdownDoc = markdownDoc;
    }

    public String getName() {
        return name;
    }

    public String getMarkdownDoc() {
        return markdownDoc;
    }
}