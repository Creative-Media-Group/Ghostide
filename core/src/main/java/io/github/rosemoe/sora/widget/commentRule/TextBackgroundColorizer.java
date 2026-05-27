package io.github.rosemoe.sora.langs.java;

import android.graphics.Color;
import androidx.core.graphics.ColorUtils;
import io.github.rosemoe.sora.data.Span;
import io.github.rosemoe.sora.text.TextAnalyzeResult;
import io.github.rosemoe.sora.text.TextStyle;
import io.github.rosemoe.sora.widget.EditorColorScheme;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * TextBackgroundColorizer - Highlights words/phrases inside Java strings with background color
 * 
 * ⚠️ CRITICAL: Uses 3-span logic (start/middle/end). Removing any span WILL crash the editor!
 * 
 * USAGE:
 * 1. Create instance: TextBackgroundColorizer colorizer = new TextBackgroundColorizer();
 * 2. Add rules:
 *    - colorizer.addWordRule("ali", Color.RED);           // exact word
 *    - colorizer.addPrefixRule("@", Color.YELLOW);        // starts with prefix
 * 3. In STRING_LITERAL case:
 *    colorizer.processWithThreeSpans(result, line, column, text1, EditorColorScheme.javastring);
 * 
 * HOW IT WORKS:
 * - Span 1: Colored background + auto text color (black/white based on luminance)
 * - Span 2: Resets color at last character (transparent background)
 * - Span 3: Resets after the word (transparent background)
 * 
 * RULES:
 * - Patterns are case-sensitive by default
 * - Use regex: addRule(Pattern.compile("(?i)todo"), Color.ORANGE) for case-insensitive
 * 
 * @see JavaCodeAnalyzer#STRING_LITERAL case for integration example
 */

public class TextBackgroundColorizer {

    private final Map<Pattern, Integer> rules = new HashMap<>();

    /**
     * اضافه کردن قانون: هر متنی که با prefix شروع بشه، یه رنگ پس زمینه بگیره
     *
     * @param prefix مثلا "#" یا "@" یا "TODO:"
     * @param backgroundColor رنگ پس زمینه (مثل Color.RED)
     */
    public void addPrefixRule(String prefix, int backgroundColor) {
        Pattern pattern = Pattern.compile(Pattern.quote(prefix) + "\\w+");
        rules.put(pattern, backgroundColor);
    }

    /**
     * اضافه کردن قانون: کلمه خاص
     *
     * @param word مثلا "ali"
     * @param backgroundColor رنگ پس زمینه
     */
    public void addWordRule(String word, int backgroundColor) {
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(word) + "\\b");
        rules.put(pattern, backgroundColor);
    }

    /**
     * پردازش string literal با منطق سه اسپن (همون کاری که با # رنگ کردی)
     *
     * @param result خروجی آنالایزر
     * @param line خط
     * @param column موقعیت شروع رشته (جایی که " هست)
     * @param stringText محتوای کامل رشته (با دابل کوتیشن)
     * @param defaultStringColor رنگ پیش فرض رشته (مثل EditorColorScheme.javastring)
     */
    public void processWithThreeSpans(TextAnalyzeResult result, int line, int column,
            String stringText, int defaultStringColor) {

        if (stringText.length() < 2) return;
        String content = stringText.substring(1, stringText.length() - 1);
        int quoteOffset = 1;

        for (Map.Entry<Pattern, Integer> entry : rules.entrySet()) {
            Pattern pattern = entry.getKey();
            int bgColor = entry.getValue();

            Matcher matcher = pattern.matcher(content);
            while (matcher.find()) {
                int matchStart = column + quoteOffset + matcher.start();
                int matchEnd = column + quoteOffset + matcher.end();
                int matchLength = matcher.end() - matcher.start();

                // ========== سه اسپن دقیقاً مثل کد اصلی ==========

                int textColor;
                if (ColorUtils.calculateLuminance(bgColor) > 0.5) {
                    textColor = EditorColorScheme.black;
                } else {
                    textColor = EditorColorScheme.white;
                }

                Span firstSpan = Span.obtain(matchStart,
                        TextStyle.makeStyle(textColor, 0, true, false, false, false, true));
                if (firstSpan != null) {
                    firstSpan.setBackgroundColorMy(bgColor);
                    result.add(line, firstSpan);
                }

                // 2. اسپن وسط: درست روی آخرین کاراکتر متن پیدا شده
                Span middleSpan = Span.obtain(matchEnd - 1, defaultStringColor);
                if (middleSpan != null) {
                    middleSpan.setBackgroundColorMy(Color.TRANSPARENT);
                    result.add(line, middleSpan);
                }

                // 3. اسپن آخر: یک کاراکتر بعد از پایان متن
                Span endSpan = Span.obtain(matchEnd,
                        TextStyle.makeStyle(defaultStringColor));
                if (endSpan != null) {
                    endSpan.setBackgroundColorMy(Color.TRANSPARENT);
                    result.add(line, endSpan);
                }
            }
        }
    }

    public void clearRules() {
        rules.clear();
    }
}