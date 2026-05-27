package lsp4custom.com.ninjacoder.customhtmllsp;

import android.util.Log;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import io.github.rosemoe.sora.data.CompletionItem;
import io.github.rosemoe.sora.langs.html.HTMLLanguage;
import io.github.rosemoe.sora.widget.TextSummry.HTMLConstants;
import io.github.rosemoe.sora.widget.Transilt;
import ir.ninjacoder.ghostide.core.GhostIdeAppLoader;
import ir.ninjacoder.ghostide.core.utils.DataUtil;

public class Css3Server {
    private Random RANDOM = new Random();
    private int COLORS_TO_GENERATE = 20;
    protected HTMLConstants htmlconfig;
    private static List<Materialize> cachedMaterializeItems = null;
    private String[] cssUnits = {
            "px", "em", "rem", "%", "vw", "vh", "vmin", "vmax", "in", "cm", "mm", "pt", "pc", "ch", "ex",
            "fr", "lh", "rlh"
    };
    private String[] types = {
            "text",
            "password",
            "email",
            "number",
            "tel",
            "url",
            "date",
            "time",
            "datetime-local",
            "color",
            "range",
            "checkbox",
            "radio",
            "file",
            "hidden",
            "search"
    };
    private String[] textAlignValues = {"left", "right", "center", "justify", "start", "end"};

    public Css3Server() {
        htmlconfig = new HTMLConstants();
    }

    public void hot(List<CompletionItem> list, String prefix) {
        if (prefix == null) prefix = "";
        new Css3Attr().install(list, prefix);
        handleCssColors(list, prefix);
        TypeValue(list, prefix);
        list.addAll(CodeSnippet.getCssShortcuts(prefix));
        toMaterializeImproved(list, prefix);
        new KeyWordConst().cssFont(list, prefix);
        handleMargin(list, prefix);
        handlePadding(list, prefix);
        handleBorder(list, prefix);
        handleCssFunctions(list, prefix);
        setColorRandom(list, prefix);
        handlePseudoSelectors(list, prefix);
    }

    private void handlePseudoSelectors(List<CompletionItem> list, String prefix) {
        if (prefix == null) return;

        // Pseudo‑elements (::)
        int doubleColon = prefix.lastIndexOf("::");
        if (doubleColon != -1) {
            String search = prefix.substring(doubleColon + 2).toLowerCase();
            for (CssSelect sel : PseudoData.getPseudoElements()) {
                if (sel.getName().startsWith(search)) {
                    list.add(css("::" + sel.getName(), sel.getMarkdownDoc(), "Pseudo‑element"));
                }
            }
            return;
        }

        int singleColon = prefix.lastIndexOf(':');
        if (singleColon != -1) {
            String search = prefix.substring(singleColon + 1).toLowerCase();
            for (CssSelect sel : PseudoData.getPseudoClasses()) {
                if (sel.getName().startsWith(search)) {
                    list.add(css(":" + sel.getName(), sel.getMarkdownDoc(), "Pseudo‑class"));
                }
            }
        }
    }

    public void install(List<CompletionItem> list, String prfex) {}

    private void handleCssColors(List<CompletionItem> list, String prefix) {
        String propertyName = "";
        if (prefix.contains("color:") || prefix.contains("color: ")) propertyName = "color";
        else if (prefix.startsWith("background-color:")) propertyName = "background-color";
        else if (prefix.startsWith("border-color:")) propertyName = "border-color";
        else if (prefix.startsWith("outline-color:")) propertyName = "outline-color";
        else if (prefix.startsWith("text-decoration-color:"))
            propertyName = "text-decoration-color";
        else if (prefix.startsWith("column-rule-color:")) propertyName = "column-rule-color";
        else if (prefix.startsWith("caret-color:")) propertyName = "caret-color";
        else if (prefix.startsWith("background-shadow:")) propertyName = "background-shadow";
        else if (prefix.startsWith("filter:")) propertyName = "filter";
        else if (prefix.startsWith("mask-border:")) propertyName = "mask-border";
        else if (prefix.startsWith("border-top-color:")) propertyName = "border-top-color";
        else if (prefix.startsWith("border-right-color:")) propertyName = "border-right-color";
        else if (prefix.startsWith("border-bottom-color:")) propertyName = "border-bottom-color";
        else if (prefix.startsWith("border-left-color:")) propertyName = "border-left-color";
        else if (prefix.startsWith("text-shadow:")) propertyName = "text-shadow";
        else if (prefix.startsWith("box-shadow:")) propertyName = "box-shadow";
        else if (prefix.startsWith("border-image-source:")) propertyName = "border-image-source";
        else if (prefix.startsWith("border-image-slice:")) propertyName = "border-image-slice";
        else if (prefix.startsWith("border-image-width:")) propertyName = "border-image-width";
        else if (prefix.startsWith("border-image-outset:")) propertyName = "border-image-outset";
        if (!propertyName.isEmpty()) {
            String colorPrefix = prefix.substring(propertyName.length() + 1);
            for (String color : HTMLLanguage.colorsCss) {
                if (color.startsWith(colorPrefix)) {
                    list.add(css(color, htmlconfig.CssColor, propertyName + ": " + color + " ;"));
                }
            }
        }
    }

    public void TypeValue(List<CompletionItem> list, String prefix) {
        if (prefix.startsWith("type=") || prefix.startsWith("type")) {
            String typePrefix = prefix.substring("type=".length());
            String typePr = prefix.substring("type".length());
            for (String type : types) {
                if (type.startsWith(typePrefix) || type.startsWith(typePr)) {
                    list.add(css("type=\"" + type + "\"", "Type"));
                }
            }
            return;
        }
        if (prefix.startsWith("lang=")) {
            String langPrefix = prefix.substring("lang=".length()).trim();
            for (var it : Transilt.arrf2) {
                if (it.startsWith(langPrefix)) {
                    list.add(css("lang=\"" + it + "\"", "Langs"));
                }
            }
        }
        if (prefix.startsWith("text-align:")) {
            String valPrefix = prefix.substring("text-align:".length()).trim();
            for (var it : textAlignValues) {
                if (it.startsWith(valPrefix)) {
                    list.add(css("text-align:" + it + " ;", "css Al"));
                }
            }
        }
    }

    private void toMaterializeImproved(List<CompletionItem> list, String prefix) {
        if (cachedMaterializeItems == null) {
            cachedMaterializeItems = new ArrayList<>();
            try (InputStream inputStream = GhostIdeAppLoader.getContext().getAssets().open("materialize.min.css")) {
                String content = DataUtil.copyFromInputStream(inputStream);
                Pattern pattern = Pattern.compile("\\.(?!\\d)([\\w-]+)");
                Matcher matcher = pattern.matcher(content);
                while (matcher.find()) {
                    cachedMaterializeItems.add(new Materialize("materialize", matcher.group(1)));
                }
            } catch (Exception e) {
                Log.e("Css3Server", "Error loading materialize cache", e);
            }
        }
        if (prefix.startsWith("class=")) {
            String typePrefix = prefix.substring("class=".length() + 1).trim();
            for (Materialize it : cachedMaterializeItems) {
                if (it.getId().startsWith(typePrefix)) {
                    list.add(css("class=\"" + it.getId() + "\"", it.getName()));
                }
            }
        }
    }

    private void handleMargin(List<CompletionItem> list, String prefix) {
        String[] marginProps = {
                "margin:", "margin-top:", "margin-right:", "margin-bottom:", "margin-left:"
        };
        for (String prop : marginProps) {
            if (prefix.startsWith(prop)) {
                String valuePart = prefix.substring(prop.length());
                Matcher m = Pattern.compile("^(\\d+(?:\\.\\d+)?)([a-z%]*)").matcher(valuePart);
                if (m.matches()) {
                    String number = m.group(1);
                    String partialUnit = m.group(2);
                    for (String unit : cssUnits) {
                        if (unit.startsWith(partialUnit)) {
                            list.add(css(prop + number + unit + ";", "CssMargin"));
                        }
                    }
                } else if (valuePart.isEmpty() || valuePart.matches("\\s*")) {
                    for (String unit : cssUnits) {
                        list.add(css(prop + "0" + unit + ";", "CssMargin"));
                    }
                    list.add(css(prop + "auto;", "CssMargin"));
                }
                break;
            }
        }
        handleLayoutProperties(list, prefix);
    }

    private void handleLayoutProperties(List<CompletionItem> list, String prefix) {
        if (prefix.startsWith("display:")) {
            String[] displays = {
                    "block",
                    "inline",
                    "inline-block",
                    "flex",
                    "inline-flex",
                    "grid",
                    "inline-grid",
                    "none",
                    "table",
                    "list-item"
            };
            String valPrefix = prefix.substring("display:".length()).trim();
            for (String d : displays) {
                if (d.startsWith(valPrefix)) list.add(css("display: " + d + ";", "CssDisplay"));
            }
        } else if (prefix.startsWith("position:")) {
            String[] positions = {"static", "relative", "absolute", "fixed", "sticky"};
            String valPrefix = prefix.substring("position:".length()).trim();
            for (String p : positions) {
                if (p.startsWith(valPrefix)) list.add(css("position: " + p + ";", "CssPosition"));
            }
        } else if (prefix.startsWith("flex-direction:")) {
            String[] dirs = {"row", "row-reverse", "column", "column-reverse"};
            String valPrefix = prefix.substring("flex-direction:".length()).trim();
            for (String d : dirs) {
                if (d.startsWith(valPrefix)) list.add(css("flex-direction: " + d + ";", "CssFlex"));
            }
        } else if (prefix.startsWith("justify-content:")) {
            String[] vals = {
                    "flex-start", "flex-end", "center", "space-between", "space-around", "space-evenly"
            };
            String valPrefix = prefix.substring("justify-content:".length()).trim();
            for (String v : vals) {
                if (v.startsWith(valPrefix))
                    list.add(css("justify-content: " + v + ";", "CssFlex"));
            }
        } else if (prefix.startsWith("align-items:")) {
            String[] vals = {"stretch", "flex-start", "flex-end", "center", "baseline"};
            String valPrefix = prefix.substring("align-items:".length()).trim();
            for (String v : vals) {
                if (v.startsWith(valPrefix)) list.add(css("align-items: " + v + ";", "CssFlex"));
            }
        } else if (prefix.startsWith("grid-template-columns:")) {
            list.add(css("grid-template-columns: repeat(3, 1fr);", "CssGrid"));
            list.add(css("grid-template-columns: 1fr 2fr 1fr;", "CssGrid"));
        } else if (prefix.startsWith("grid-template-rows:")) {
            list.add(css("grid-template-rows: auto 1fr auto;", "CssGrid"));
        }
        handleCssFunctions(list, prefix);
    }

    private void handleCssFunctions(List<CompletionItem> list, String prefix) {
        String
                [] colorFunctions = {"rgb(", "rgba(", "hsl(", "hsla(", "hwb(", "lab(", "lch(", "color("};
        for (String func : colorFunctions) {
            if (prefix.contains(func)) {
                int idx = prefix.indexOf(func);
                String before = prefix.substring(0, idx);
                String after = prefix.substring(idx + func.length());
                if (after.isEmpty() || after.matches("\\s*")) {
                    if (func.equals("rgb(")) {
                        list.add(css(before + "rgb(0, 0, 0)", "CssFunction", before + "rgb(0, 0, 0)"));
                        list.add(css(before + "rgb(255, 255, 255)", "CssFunction"));
                    } else if (func.equals("rgba(")) {
                        list.add(css(before + "rgba(0, 0, 0, 0.5)", "CssFunction"));
                    } else if (func.equals("var(")) {
                        list.add(css(before + "var(--custom-variable)", "CssFunction"));
                    }
                }
                break;
            }
        }
        if (prefix.contains("var(")) {
            Pattern varPattern = Pattern.compile("var\\((--[\\w-]+)\\)");
            Matcher m = varPattern.matcher(prefix);
            if (m.find()) {
                String varName = m.group(1);
                list.add(css("var(" + varName + ", fallback)", "CssVariable"));
            } else if (prefix.endsWith("var(")) {
                list.add(css("var(--my-color)", "CssVariable", "var(--my-color)"));
            }
        }
        if (prefix.contains("calc(") && prefix.endsWith("calc(")) {
            list.add(css("calc(100% - 20px)", "CssFunction"));
            list.add(css("calc(100vh - 50px)", "CssFunction"));
        }
    }

    private void handlePadding(List<CompletionItem> list, String prefix) {
        list.addAll(getPaddingCompletionsImproved(prefix));
    }

    private List<CompletionItem> getPaddingCompletionsImproved(String prefix) {
        List<CompletionItem> result = new ArrayList<>();
        String decimalPattern = "(\\d+(?:\\.\\d+)?)([a-z%]*)";
        if (prefix.matches("^\\d+(?:\\.\\d+)?$")) {
            for (String unit : cssUnits) {
                result.add(css(prefix + unit, "CssUnit"));
            }
            return result;
        }
        Matcher unitMatcher = Pattern.compile("^" + decimalPattern).matcher(prefix);
        if (unitMatcher.matches()) {
            String number = unitMatcher.group(1);
            String partialUnit = unitMatcher.group(2);
            for (String unit : cssUnits) {
                if (unit.startsWith(partialUnit)) {
                    result.add(css(number + unit, "CssUnit"));
                }
            }
            return result;
        }
        String[] properties = {
                "padding:", "padding-top:", "padding-right:", "padding-bottom:", "padding-left:"
        };
        for (String prop : properties) {
            if (prefix.startsWith(prop)) {
                String valuePart = prefix.substring(prop.length());
                Matcher valueMatcher = Pattern.compile("^" + decimalPattern).matcher(valuePart);
                if (valueMatcher.matches()) {
                    String number = valueMatcher.group(1);
                    String partialUnit = valueMatcher.group(2);
                    for (String unit : cssUnits) {
                        if (unit.startsWith(partialUnit)) {
                            result.add(css(prop + number + unit, "CssPadding"));
                        }
                    }
                }
                break;
            }
        }
        return result;
    }

    private void handleBorder(List<CompletionItem> list, String prefix) {
        String[] borderProps = {
                "border:", "border-width:", "border-style:", "border-color:",
                "border-top:", "border-right:", "border-bottom:", "border-left:"
        };
        String[] borderStyles = {
                "solid", "dashed", "dotted", "double", "groove", "ridge", "inset", "outset", "none", "hidden"
        };
        for (String prop : borderProps) {
            if (prefix.startsWith(prop)) {
                String valuePart = prefix.substring(prop.length()).trim();
                if (prop.endsWith("color:")) {
                    for (String color : HTMLLanguage.colorsCss) {
                        if (color.startsWith(valuePart)) {
                            list.add(css(prop + " " + color + ";", htmlconfig.CssColor));
                        }
                    }
                } else if (prop.endsWith("style:")) {
                    for (String style : borderStyles) {
                        if (style.startsWith(valuePart)) {
                            list.add(css(prop + " " + style + ";", "CssBorderStyle"));
                        }
                    }
                } else if (prop.endsWith("width:")) {
                    Matcher m = Pattern.compile("^(\\d+(?:\\.\\d+)?)([a-z%]*)").matcher(valuePart);
                    if (m.matches()) {
                        String number = m.group(1);
                        String partialUnit = m.group(2);
                        for (String unit : cssUnits) {
                            if (unit.startsWith(partialUnit)) {
                                list.add(css(prop + " " + number + unit + ";", "CssBorderWidth"));
                            }
                        }
                    } else {
                        for (String unit : cssUnits) {
                            list.add(css(prop + " 1" + unit + ";", "CssBorderWidth"));
                        }
                        list.add(css(prop + " thin;", "CssBorderWidth"));
                        list.add(css(prop + " medium;", "CssBorderWidth"));
                        list.add(css(prop + " thick;", "CssBorderWidth"));
                    }
                } else {
                    list.add(css(prop + " 1px solid black;", "CssBorder"));
                    list.add(css(prop + " none;", "CssBorder"));
                }
                break;
            }
        }
    }

    public void setColorRandom(List<CompletionItem> list, String prfex) {
        List<String> fake = generateRandomColors(COLORS_TO_GENERATE);
        fake.forEach(
                it -> {
                    if (prfex.endsWith("#f")) list.add(css(it, "RandomColor"));
                });
    }

    private List<String> generateRandomColors(int count) {
        List<String> colors = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            colors.add(generateRandomHexColor());
        }
        return colors;
    }

    private String generateRandomHexColor() {
        return String.format("#%06X", RANDOM.nextInt(0xFFFFFF + 1));
    }

    public void toAndroidManifestXml(List<CompletionItem> list, String prefix) {
        String propeName = "";
        if (prefix.startsWith("name=")) propeName = "name";
        if (!propeName.isEmpty()) {
            String typePrefix = prefix.substring(propeName.length() + 1).trim();
            for (var it : PermissionGroup.values()) {
                if (it.name().contains(typePrefix)) {
                    list.add(css(it.name(), it.name(), "android:name=" + "\"" + it.getConstant() + "\""));
                }
            }
        }
        try {
            toAndroidAttr(list, prefix);
        } catch (Exception e) {
            Log.e("Error to load", e.getMessage());
        }
    }

    void toAndroidAttr(List<CompletionItem> list, String prefix) throws Exception {
        String propName = "";
        if (prefix.startsWith("name=")) propName = "name";
        var openFile = GhostIdeAppLoader.getContext().getAssets().open("android.R.attrs.json");
        List<Map<String, String>> itemReadattr = new Gson()
                .fromJson(
                        DataUtil.copyFromInputStream(openFile),
                        new TypeToken<List<Map<String, String>>>() {}.getType());
        if (!propName.isEmpty()) {
            var typePrfex = prefix.substring(propName.length() + 1).trim();
            for (var it : itemReadattr) {
                var isname = it.containsKey("names") ? it.get("names") : "Not found";
                var issince = it.containsKey("since") ? it.get("since") : "";
                if (isname.startsWith(typePrfex)) {
                    list.add(css("name= " + "\"" + "@android/attr:" + isname + "\"", isname + " " + issince));
                }
            }
        }
    }

    public CompletionItem css(String attr, String desc, String data) {
        final var item = new CompletionItem(attr, data, desc);
        item.cursorOffset(item.commit.length() - 1);
        return item;
    }

    public CompletionItem css(String data, String val) {
        final var item = new CompletionItem(data, val);
        item.cursorOffset(item.commit.length() - 1);
        return item;
    }
}
