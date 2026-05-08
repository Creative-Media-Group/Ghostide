package ir.ninjacoder.ghostide.core.fragments;

import io.github.rosemoe.sora.interfaces.EditorLanguage;
import io.github.rosemoe.sora.langs.scala.ScalaLanguage;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.langs.css3.CSS3Language;
import io.github.rosemoe.sora.langs.python.PythonLang;
import io.github.rosemoe.sora.langs.cpp.CppLanguage;
import io.github.rosemoe.sora.langs.html.HTMLLanguage;
import io.github.rosemoe.sora.langs.javascript.JavaScriptLanguage;
import io.github.rosemoe.sora.langs.sass.SassLangCompat;
import io.github.rosemoe.sora.langs.universal.UniversalLanguage;
import io.github.rosemoe.sora.langs.desc.CDescription;
import io.github.rosemoe.sora.langs.json.JsonLanguage;
import io.github.rosemoe.sora.langs.java.JavaLanguage;
import io.github.rosemoe.sora.langs.csharp.CSharpLanguage;
import io.github.rosemoe.sora.langs.xml.XMLLanguage;
import io.github.rosemoe.sora.langs.ghostthemelang.ghostlang.ghostlangs;
import io.github.rosemoe.sora.langs.ninjalang.NinjaLang;
import io.github.rosemoe.sora.langs.desc.ShellDescription;
import io.github.rosemoe.sora.langs.svg.SvgLang;
import io.github.rosemoe.sora.langs.markdown.MarkDownLang;
import io.github.rosemoe.sora.langs.php.PHPLanguage;
import io.github.rosemoe.sora.langs.desc.GoDescription;
import io.github.rosemoe.sora.langs.desc.SwiftDescription;
import io.github.rosemoe.sora.langs.desc.RubyDescription;
import io.github.rosemoe.sora.langs.dart.DartLang;
import io.github.rosemoe.sora.langs.kotlin.KotlinLanguage;
import io.github.rosemoe.sora.langs.groovy.lang.GroovyLanguage;
import io.github.rosemoe.sora.langs.smali.SMLang;
import io.github.rosemoe.sora.langs.antlrlang.ANTLRV4Lang;
import io.github.rosemoe.sora.langs.typescript.TsLang;
import io.github.rosemoe.sora.langs.properties.Propertieslangs;
import io.github.rosemoe.sora.langs.sql.MySqlLang;
import io.github.rosemoe.sora.langs.Javacc.JavaccLang;
import io.github.rosemoe.sora.langs.glsllang.GLSLLang;
import io.github.rosemoe.sora.langs.yml.YmlLang;
import io.github.rosemoe.sora.langs.jsx.JavaScriptJsxLanguage;
import io.github.rosemoe.sora.langs.less.LessLang;
import io.github.rosemoe.sora.langs.rust.RustLang;
import io.github.rosemoe.sora.langs.zig.ZigLanguage;
import io.github.rosemoe.sora.langs.lua.LuaLang;
import io.github.rosemoe.sora.langs.toml.TomlLang;

import ir.ninjacoder.ghostide.core.IdeEditor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class LanguageDetector {

  private final Map<String, Function<CodeEditor, EditorLanguage>> languageMap;
  private static LanguageDetector instance;

  public LanguageDetector() {
    languageMap = new HashMap<>();
    init();
  }

  public static LanguageDetector getInstance() {
    if (instance == null) {
      instance = new LanguageDetector();
    }
    return instance;
  }

  private void init() {
    // CSS
    put(List.of(".css"), editor -> new CSS3Language((IdeEditor) editor));

    // Python
    put(List.of(".py"), editor -> new PythonLang((IdeEditor) editor));

    // C++
    put(
        List.of(".cpp", ".cxx", ".cc", ".c++", ".h", ".hpp", ".hxx", ".hh", ".inl", ".tcc", ".ipp"),
        editor -> new CppLanguage());

    // HTML
    put(
        List.of(".html", ".htm", ".xhtml", ".shtml", ".shtm"),
        editor -> new HTMLLanguage((IdeEditor) editor));

    // JavaScript
    put(List.of(".js"), editor -> new JavaScriptLanguage(editor));

    // SCSS
    put(
        List.of(".scss"),
        editor -> {
          SassLangCompat sass = new SassLangCompat();
          sass.setSassMod(false);
          return sass;
        });

    // C
    put(List.of(".c"), editor -> new UniversalLanguage(new CDescription()));

    // JSON
    put(List.of(".json"), editor -> new JsonLanguage(editor));

    // Java
    put(List.of(".java"), editor -> new JavaLanguage((IdeEditor) editor));

    // C#
    put(List.of(".cs"), editor -> new CSharpLanguage());

    // XML
    put(
        List.of(".xml"),
        editor -> {
          XMLLanguage xml = new XMLLanguage();
          xml.setSyntaxCheckEnable(true);
          return xml;
        });

    // Ghost
    put(List.of(".ghost"), editor -> new ghostlangs());

    // Ninja
    put(List.of(".ninja"), editor -> new NinjaLang());

    // Shell
    put(List.of(".sh"), editor -> new UniversalLanguage(new ShellDescription()));

    // SVG
    put(List.of(".svg"), editor -> new SvgLang((IdeEditor) editor));

    // Markdown
    put(List.of(".md"), editor -> new MarkDownLang());

    // PHP
    put(List.of(".php"), editor -> new PHPLanguage((IdeEditor) editor));

    // Go
    put(List.of(".go"), editor -> new UniversalLanguage(new GoDescription()));

    // Swift
    put(List.of(".swift"), editor -> new UniversalLanguage(new SwiftDescription()));

    // Ruby
    put(List.of(".rb", ".rbw"), editor -> new UniversalLanguage(new RubyDescription()));

    // Dart
    put(List.of(".dart"), editor -> new DartLang());

    // Kotlin
    put(List.of(".kt"), editor -> new KotlinLanguage());

    // Groovy
    put(List.of(".groovy", ".gradle"), editor -> new GroovyLanguage());

    // Smali
    put(List.of(".smali"), editor -> new SMLang());

    // ANTLR4
    put(List.of(".g4"), editor -> new ANTLRV4Lang());

    // TypeScript
    put(List.of(".ts", ".tsx"), editor -> new TsLang(editor));

    // Properties
    put(List.of(".properties"), editor -> new Propertieslangs());

    // SQL
    put(List.of(".sql"), editor -> new MySqlLang());

    // JavaCC
    put(List.of(".jj"), editor -> new JavaccLang((IdeEditor) editor));

    // GLSL
    put(List.of(".frag"), editor -> new GLSLLang());

    // Sass
    put(
        List.of(".sass"),
        editor -> {
          SassLangCompat sass = new SassLangCompat();
          sass.setSassMod(true);
          return sass;
        });

    // YML
    put(List.of(".yml"), editor -> new YmlLang());

    // JSX
    put(List.of(".jsx"), editor -> new JavaScriptJsxLanguage());

    // Less
    put(List.of(".less"), editor -> new LessLang(editor));

    // Rust
    put(List.of(".rs"), editor -> new RustLang((IdeEditor) editor));

    // Zig
    put(List.of(".zig"), editor -> new ZigLanguage((IdeEditor) editor));

    // Lua
    put(List.of(".lua"), editor -> new LuaLang());

    // TOML
    put(List.of(".toml"), editor -> new TomlLang(editor));

    // Scala
    put(List.of(".scala"), editor -> new ScalaLanguage(editor));
  }

  private void put(List<String> extensions, Function<CodeEditor, EditorLanguage> languageProvider) {
    for (String ext : extensions) {
      languageMap.put(ext, languageProvider);
    }
  }

  public void detectAndSetLanguage(CodeEditor editor, String filePath) {
    if (filePath == null) return;

    String extension = getFileExtension(filePath);
    Function<CodeEditor, EditorLanguage> languageProvider = languageMap.get(extension);

    if (languageProvider != null) {
      editor.setEditorLanguage(languageProvider.apply(editor));
    }
  }

  private String getFileExtension(String filePath) {
    int lastDot = filePath.lastIndexOf('.');
    if (lastDot == -1) return "";
    return filePath.substring(lastDot).toLowerCase();
  }
}
