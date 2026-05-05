/*
 *    sora-editor - the awesome code editor for Android
 *    https://github.com/Rosemoe/sora-editor
 *    Copyright (C) 2020-2022  Rosemoe
 *
 *     This library is free software; you can redistribute it and/or
 *     modify it under the terms of the GNU Lesser General Public
 *     License as published by the Free Software Foundation; either
 *     version 2.1 of the License, or (at your option) any later version.
 *
 *     This library is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 *     Lesser General Public License for more details.
 *
 *     You should have received a copy of the GNU Lesser General Public
 *     License along with this library; if not, write to the Free Software
 *     Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301
 *     USA
 *
 *     Please contact Rosemoe by email 2073412493@qq.com if you need
 *     additional information or have any questions
 */
package io.github.rosemoe.sora.widget;

import android.util.SparseIntArray;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class manages the colors of editor. You can use color ids that are not in pre-defined id
 * pool due to new languages.
 *
 * <p>This is also the default color scheme of editor. Be careful to change this class, because this
 * can cause its subclasses behave differently and some subclasses did not apply their default
 * colors to some color ids. So change to this can cause sub themes to change as well.
 *
 * <p>Typically, you can use this class to set color of editor directly with {@link #setColor(int,
 * int)} in a thread with looper.
 *
 * <p>gd.setColor(0xFF1F1B1C); gd.setStroke(1,0xFFFFB49D); However, we also accept you to extend
 * this class to customize your own ColorScheme to use different default colors. Subclasses is
 * expected to override {@link #applyDefault()} to define colors, though other methods are not
 * final. After overriding this method, you will have to call super class's applyDefault() and then
 * a series of {@link #setColor(int, int)} calls to apply your colors.
 *
 * <p>Note that new colors can be added in newer version of editor, it is dangerous not to call
 * super.applyDefault(), which can cause newer editor works wrongly.
 *
 * <p>For more pre-defined color schemes, please turn to package
 * io.github.rosemoe.editor.widget.schemes
 *
 * <p>Thanks to liyujiang-gzu (GitHub @liyujiang-gzu) for contribution to color schemes
 *
 * @author Rose
 */
public class EditorColorScheme {

    public static final int PROBLEM_TYPO = 37;
    public static final int PROBLEM_WARNING = 36;
    public static final int PROBLEM_ERROR = 35;
    public static final int PROBLEM_UNUSED = 38;
    public static final int LINKCOLORS = 39;
    public static final int GHOSTTEXTHINT = 40;

    public static final int ATTRIBUTE_VALUE = 34;
    public static final int ATTRIBUTE_NAME = 33;
    public static final int HTML_TAG = 32;
    public static final int ANNOTATION = 28;
    public static final int FUNCTION_NAME = 27;
    public static final int IDENTIFIER_NAME = 26;
    public static final int IDENTIFIER_VAR = 25;
    public static final int LITERAL = 24;
    public static final int OPERATOR = 23;
    public static final int COMMENT = 22;
    public static final int KEYWORD = 21;

    public static final int NON_PRINTABLE_CHAR = 31;

    /** Use zero if the text color should not be changed */
    public static final int TEXT_SELECTED = 30;

    public static final int MATCHED_TEXT_BACKGROUND = 29;
    public static final int AUTO_COMP_PANEL_CORNER = 20;
    public static final int AUTO_COMP_PANEL_BG = 19;

    /** No longer supported */
    public static final int LINE_BLOCK_LABEL = 18;

    public static final int LINE_NUMBER_PANEL_TEXT = 17;
    public static final int LINE_NUMBER_PANEL = 16;
    public static final int BLOCK_LINE_CURRENT = 15;
    public static final int BLOCK_LINE = 14;
    public static final int SCROLL_BAR_TRACK = 13;
    public static final int SCROLL_BAR_THUMB_PRESSED = 12;
    public static final int SCROLL_BAR_THUMB = 11;
    public static final int UNDERLINE = 10;
    public static final int CURRENT_LINE = 9;
    public static final int SELECTION_HANDLE = 8;
    public static final int SELECTION_INSERT = 7;
    public static final int SELECTED_TEXT_BACKGROUND = 6;
    public static final int TEXT_NORMAL = 5;
    public static final int WHOLE_BACKGROUND = 4;
    public static final int LINE_NUMBER_BACKGROUND = 3;
    public static final int LINE_NUMBER = 2;
    public static final int LINE_DIVIDER = 1;

    public static final int BLOCK_LINE_SELECTOR = 45;
    public static final int print = 46;
    public static final int Ninja = 47;
    public static final int Pro = 48;
    public static final int PBG = 49;
    public static final int STO = 50;
    public static final int TEXTCOLORINIER = 51;
    public static final int TEXTCOLORHDER = 52;
    public static final int TEXTCOLORFORGRAND = 53;
    public static final int TEXTCOLORIGOR = 54;
    public static final int aliceblue = 55;
    public static final int antiquewhite = 56;
    public static final int aqua = 57;
    public static final int aquamarine = 58;
    public static final int azure = 59;
    public static final int beige = 60;
    public static final int bisque = 61;
    public static final int black = 62;
    public static final int blanchedalmond = 63;
    public static final int blue = 64;
    public static final int blueviolet = 65;
    public static final int brown = 66;
    public static final int burlywood = 67;
    public static final int cadetblue = 68;
    public static final int chartreuse = 69;
    public static final int chocolate = 70;
    public static final int coral = 71;
    public static final int cornflowerblue = 72;
    public static final int cornsilk = 73;
    public static final int crimson = 74;
    public static final int cyan = 75;
    public static final int darkblue = 76;
    public static final int darkcyan = 77;
    public static final int darkgoldenrod = 78;
    public static final int darkgray = 79;
    public static final int darkgreen = 80;
    public static final int darkkhaki = 81;
    public static final int darkmagenta = 82;
    public static final int darkolivegreen = 83;
    public static final int darkorange = 84;
    public static final int darkorchid = 85;
    public static final int darkred = 86;
    public static final int darksalmon = 87;
    public static final int darkseagreen = 88;
    public static final int darkslateblue = 89;
    public static final int darkslategray = 90;
    public static final int darkturquoise = 91;
    public static final int darkviolet = 92;
    public static final int deeppink = 93;
    public static final int deepskyblue = 94;
    public static final int dimgray = 95;
    public static final int dodgerblue = 96;
    public static final int firebrick = 97;
    public static final int floralwhite = 98;
    public static final int forestgreen = 99;
    public static final int fuchsia = 100;
    public static final int gainsboro = 101;
    public static final int ghostwhite = 102;
    public static final int gold = 103;
    public static final int goldenrod = 104;
    public static final int gray = 105;
    public static final int green = 106;
    public static final int greenyellow = 107;
    public static final int honeydew = 108;
    public static final int hotpink = 109;
    public static final int indianred = 110;
    public static final int indigo = 111;
    public static final int ivory = 112;
    public static final int khaki = 113;
    public static final int lavender = 114;
    public static final int lavenderblush = 115;
    public static final int lawngreen = 116;
    public static final int lemonchiffon = 117;
    public static final int lightblue = 118;
    public static final int lightcoral = 119;
    public static final int lightcyan = 120;
    public static final int lightgoldenrodyellow = 121;
    public static final int lightgray = 122;
    public static final int lightgreen = 123;
    public static final int lightpink = 124;
    public static final int lightsalmon = 125;
    public static final int lightseagreen = 126;
    public static final int lightskyblue = 127;
    public static final int lightslategray = 128;
    public static final int lightsteelblue = 129;
    public static final int lightyellow = 130;
    public static final int lime = 131;
    public static final int limegreen = 132;
    public static final int linen = 133;
    public static final int magenta = 134;
    public static final int maroon = 135;
    public static final int mediumaquamarine = 136;
    public static final int mediumblue = 137;
    public static final int mediumorchid = 138;
    public static final int mediumpurple = 139;
    public static final int mediumseagreen = 140;
    public static final int mediumslateblue = 141;
    public static final int mediumspringgreen = 142;
    public static final int mediumturquoise = 143;
    public static final int mediumvioletred = 144;
    public static final int midnightblue = 145;
    public static final int mintcream = 146;
    public static final int mistyrose = 147;
    public static final int moccasin = 148;
    public static final int navajowhite = 149;
    public static final int navy = 150;
    public static final int oldlace = 151;
    public static final int olive = 152;
    public static final int olivedrab = 153;
    public static final int orange = 154;
    public static final int orangered = 155;
    public static final int orchid = 156;
    public static final int palegoldenrod = 157;
    public static final int palegreen = 158;
    public static final int paleturquoise = 159;
    public static final int palevioletred = 160;
    public static final int papayawhip = 161;
    public static final int peachpuff = 162;
    public static final int peru = 163;
    public static final int pink = 164;
    public static final int plum = 165;
    public static final int powderblue = 166;
    public static final int purple = 167;
    public static final int rebeccapurple = 168;
    public static final int red = 169;
    public static final int rosybrown = 170;
    public static final int royalblue = 171;
    public static final int saddlebrown = 172;
    public static final int salmon = 173;
    public static final int sandybrown = 174;
    public static final int seagreen = 175;
    public static final int seashell = 176;
    public static final int sienna = 177;
    public static final int silver = 178;
    public static final int skyblue = 179;
    public static final int slateblue = 180;
    public static final int slategray = 181;
    public static final int snow = 182;
    public static final int springgreen = 183;
    public static final int steelblue = 184;
    public static final int tan = 185;
    public static final int teal = 186;
    public static final int thistle = 187;
    public static final int tomato = 188;
    public static final int turquoise = 189;
    public static final int violet = 190;
    public static final int wheat = 191;
    public static final int white = 192;
    public static final int whitesmoke = 193;
    public static final int yellow = 194;
    public static final int yellowgreen = 195;
    /* colors log */
    public static final int COLOR_DEBUG = 196;
    public static final int COLOR_ERROR = 197;
    public static final int COLOR_TIP = 198;
    public static final int COLOR_WARNING = 199;
    public static final int COLOR_LOG = 200;
    public static final int STATIC_SPAN_BACKGROUND = 201;
    public static final int STATIC_SPAN_FOREGROUND = 202;

    public static final int javakeyword = 203;
    public static final int javaoprator = 204;
    public static final int javafun = 205;
    public static final int javafield = 206;
    public static final int javatype = 207;
    public static final int javaparament = 208;
    public static final int javanumber = 209;
    public static final int javastring = 210;
    public static final int javakeywordoprator = 211;

    public static final int htmltag = 212;
    public static final int htmlattr = 213;
    public static final int htmlattrname = 214;
    public static final int htmlstr = 215;
    public static final int csskeyword = 216;
    public static final int htmlsymbol = 217;
    public static final int htmlblockhash = 218;
    public static final int htmlblocknormal = 219;
    public static final int jskeyword = 220;
    public static final int jsfun = 221;
    public static final int jsoprator = 222;
    public static final int jsattr = 223;
    public static final int jsstring = 224;

    public static final int pystring = 225;
    public static final int pykeyword = 226;
    public static final int pysymbol = 227;
    public static final int pynumber = 228;
    public static final int pycolormatch1 = 229;
    public static final int pycolormatch2 = 230;
    public static final int pycolormatch3 = 231;
    public static final int pycolormatch4 = 232;

    public static final int searchcolor1 = 233;
    public static final int searchcolor2 = 234;
    public static final int searchcolor3 = 235;
    public static final int searchcolor4 = 236;
    public static final int searchcolor5 = 237;
    public static final int searchcolor6 = 238;

    public static final int phpkeyword = 239;
    public static final int phpattr = 240;
    public static final int phpsymbol = 241;
    public static final int phphtmlattr = 242;
    public static final int phphtmlkeyword = 243;
    public static final int phpcolormatch1 = 244;
    public static final int phpcolormatch2 = 245;
    public static final int phpcolormatch3 = 246;
    public static final int phpcolormatch4 = 247;
    public static final int phpcolormatch5 = 248;
    public static final int phpcolormatch6 = 249;

    public static final int tskeyword = 250;
    public static final int tsattr = 251;
    public static final int tssymbols = 252;
    public static final int tscolormatch1 = 253;
    public static final int tscolormatch2 = 254;
    public static final int tscolormatch3 = 255;
    public static final int tscolormatch4 = 256;
    public static final int tscolormatch5 = 257;
    public static final int tscolormatch6 = 258;
    public static final int tscolormatch7 = 259;

    public static final int breaklevel1 = 260;
    public static final int breaklevel2 = 261;
    public static final int breaklevel3 = 262;
    public static final int breaklevel4 = 263;
    public static final int breaklevel5 = 264;
    public static final int breaklevel6 = 265;
    public static final int breaklevel7 = 266;
    public static final int breaklevel8 = 267;
    public static final int wars = 268;

    public static final int FOREGROUND = 269;

    /** Min pre-defined color id */
    protected static final int START_COLOR_ID = 1;

    /** Max pre-defined color id (original) */
    protected static final int END_COLOR_ID = 269;

    /** Real color saver */
    protected final SparseIntArray mColors;

    /** Host editor object */
    private List<WeakReference<CodeEditor>> mEditors;

    /**
     * Create a new ColorScheme for the given editor
     *
     * @param editor Host editor
     */
    EditorColorScheme(CodeEditor editor) {
        this();
        attachEditor(editor);
    }

    /** For sub-classes */
    public EditorColorScheme() {
        mColors = new SparseIntArray();
        mEditors = new ArrayList<>();
        applyDefault();
    }

    /**
     * Subscribe changes
     *
     * <p>Called by editor
     */
    void attachEditor(CodeEditor editor) {
        Objects.requireNonNull(editor);
        for (var ref : mEditors) {
            if (ref.get() == editor) {
                return;
            }
        }
        mEditors.add(new WeakReference<>(editor));
        editor.onColorFullUpdate();
    }

    /** Unsubscribe changes */
    void detachEditor(CodeEditor editor) {
        var itr = mEditors.iterator();
        while (itr.hasNext()) {
            if (itr.next().get() == editor) {
                itr.remove();
                break;
            }
        }
    }

    /** Apply default colors */
    public void applyDefault() {
        for (int i = START_COLOR_ID; i <= END_COLOR_ID; i++) {
            applyDefault(i);
        }
    }

    /**
     * Apply default color for the given type
     *
     * @param type The type
     */
    private void applyDefault(int type) {
        int color = mColors.get(type);
        switch (type) {
            case TEXTCOLORINIER:
            case TEXTCOLORHDER:
            case TEXTCOLORFORGRAND:
            case TEXTCOLORIGOR:
            case LITERAL:
            case javakeyword:
            case javafun:
            case javafield:
            case javatype:
            case javaparament:
            case javanumber:
            case javastring:
                color = 0xFF505050;
                break;

            case LINE_NUMBER:
                color = 0xFF505050;
                break;
            case LINE_NUMBER_BACKGROUND:
            case LINE_DIVIDER:
                color = 0xeeeeeeee;
                break;
            case LINE_NUMBER_PANEL_TEXT:
                color = 0xFFFCB07D;
                break;
            case AUTO_COMP_PANEL_BG:
                color = 0xFF201B16;
                break;
            case AUTO_COMP_PANEL_CORNER:
                color = 0xffFFDCBD;
                break;
            case OPERATOR:
                color = 0xFF0066D6;
                break;
            case TEXT_NORMAL:
                color = 0xFF333333;
                break;
            case SELECTION_INSERT:
                color = 0xdd536dfe;
                break;
            case UNDERLINE:
                color = 0xff000000;
                break;
            case SELECTION_HANDLE:
                color = 0xff536dfe;
                break;
            case ANNOTATION:
                color = 0xFF03A9F4;
                break;
            case CURRENT_LINE:
                color = 0x10000000;
                break;
            case SELECTED_TEXT_BACKGROUND:
                color = 0x2D3F51B5;
                break;
            case KEYWORD:
                color = 0xFF2196F3;
                break;
            case COMMENT:
                color = 0xffa8a8a8;
                break;
            case SCROLL_BAR_THUMB:
                color = 0xffd8d8d8;
                break;
            case SCROLL_BAR_THUMB_PRESSED:
                color = 0xFF27292A;
                break;
            case BLOCK_LINE:
                color = 0xffdddddd;
                break;
            case LINE_BLOCK_LABEL:
            case SCROLL_BAR_TRACK:
            case TEXT_SELECTED:
                color = 0;
                break;
            case LINE_NUMBER_PANEL:
                color = 0xdd000000;
                break;
            case BLOCK_LINE_CURRENT:
                color = 0xff999999;
                break;
            case PROBLEM_UNUSED:
                color = 0xFF9399B2;
                break;
            case IDENTIFIER_VAR:
            case IDENTIFIER_NAME:
            case FUNCTION_NAME:
            case searchcolor1:
            case searchcolor2:
            case searchcolor3:
            case searchcolor4:
            case searchcolor5:
            case searchcolor6:
                color = 0xff333333;
                break;
            case MATCHED_TEXT_BACKGROUND:
                color = 0xffffff00;
                break;
            case NON_PRINTABLE_CHAR:
                color = 0xeecccccc;
                break;
            case PROBLEM_ERROR:
                color = 0xffff0000;
                break;
            case PROBLEM_WARNING:
                color = 0xfffff100;
                break;
            case BLOCK_LINE_SELECTOR:
                color = 0x643A93FF;
                break;
            case PROBLEM_TYPO:
                color = 0xffffffff;
                break;
            case LINKCOLORS:
                color = 0xFF03D4F9;
                break;
            case GHOSTTEXTHINT:
                color = 0xFF6A6A6A;
                break;
        }

        setColor(type, color);
    }

    /**
     * Apply a new color for the given type
     *
     * @param type The type
     * @param color New color
     */
    public void setColor(int type, int color) {

        int old = getColor(type);
        if (old == color) {
            return;
        }

        mColors.put(type, color);

        var itr = mEditors.iterator();
        while (itr.hasNext()) {
            var editor = itr.next().get();
            if (editor == null) {
                itr.remove();
            } else {
                editor.onColorUpdated(type);
            }
        }
    }

    /**
     * Get color by type
     *
     * @param type The type
     * @return The color for type
     */
    public int getColor(int type) {
        return mColors.get(type);
    }
}