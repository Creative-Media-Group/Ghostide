package ir.ninjacoder.ghostide.core.fragments;

import io.github.rosemoe.sora.interfaces.EditorLanguage;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.langs.scala.ScalaLanguage;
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
    put(List.of(".css"), editor -> new CSS3Language((IdeEditor) editor));
    put(List.of(".py"), editor -> new PythonLang((IdeEditor) editor));
    put(
        List.of(".cpp", ".cxx", ".cc", ".c++", ".h", ".hpp", ".hxx", ".hh", ".inl", ".tcc", ".ipp"),
        editor -> new CppLanguage());
    put(
        List.of(".html", ".htm", ".xhtml", ".shtml", ".shtm"),
        editor -> new HTMLLanguage((IdeEditor) editor));
    put(List.of(".js"), editor -> new JavaScriptLanguage(editor));
    put(
        List.of(".scss"),
        editor -> {
          SassLangCompat sass = new SassLangCompat();
          sass.setSassMod(false);
          return sass;
        });
    put(List.of(".c"), editor -> new UniversalLanguage(new CDescription()));
    put(List.of(".json"), editor -> new JsonLanguage(editor));
    put(List.of(".java"), editor -> new JavaLanguage((IdeEditor) editor));
    put(List.of(".cs"), editor -> new CSharpLanguage());
    put(
        List.of(".xml"),
        editor -> {
          XMLLanguage xml = new XMLLanguage();
          xml.setSyntaxCheckEnable(true);
          return xml;
        });
    put(List.of(".ghost"), editor -> new ghostlangs());
    put(List.of(".ninja"), editor -> new NinjaLang());
    put(List.of(".sh"), editor -> new UniversalLanguage(new ShellDescription()));
    put(List.of(".svg"), editor -> new SvgLang((IdeEditor) editor));
    put(List.of(".md"), editor -> new MarkDownLang());
    put(List.of(".php"), editor -> new PHPLanguage((IdeEditor) editor));
    put(List.of(".go"), editor -> new UniversalLanguage(new GoDescription()));
    put(List.of(".swift"), editor -> new UniversalLanguage(new SwiftDescription()));
    put(List.of(".rb", ".rbw"), editor -> new UniversalLanguage(new RubyDescription()));
    put(List.of(".dart"), editor -> new DartLang());
    put(List.of(".kt"), editor -> new KotlinLanguage());
    put(List.of(".groovy", ".gradle"), editor -> new GroovyLanguage());
    put(List.of(".smali"), editor -> new SMLang());
    put(List.of(".g4"), editor -> new ANTLRV4Lang());
    put(List.of(".ts", ".tsx"), editor -> new TsLang(editor));
    put(List.of(".properties"), editor -> new Propertieslangs());
    put(List.of(".sql"), editor -> new MySqlLang());
    put(List.of(".jj"), editor -> new JavaccLang((IdeEditor) editor));
    put(List.of(".frag"), editor -> new GLSLLang());
    put(
        List.of(".sass"),
        editor -> {
          SassLangCompat sass = new SassLangCompat();
          sass.setSassMod(true);
          return sass;
        });
    put(List.of(".yml"), editor -> new YmlLang());
    put(List.of(".jsx"), editor -> new JavaScriptJsxLanguage());
    put(List.of(".less"), editor -> new LessLang(editor));
    put(List.of(".rs"), editor -> new RustLang((IdeEditor) editor));
    put(List.of(".zig"), editor -> new ZigLanguage((IdeEditor) editor));
    put(List.of(".lua"), editor -> new LuaLang());
    put(List.of(".toml"), editor -> new TomlLang(editor));
    put(List.of(".scala"), editor -> new ScalaLanguage(editor));
  }

  private void put(List<String> extensions, Function<CodeEditor, EditorLanguage> languageProvider) {
    for (String ext : extensions) {
      languageMap.put(ext, languageProvider);
    }
  }

  public EditorLanguage detectLanguageOnly(String filePath, CodeEditor editor) {
    if (filePath == null) return null;
    String extension = getFileExtension(filePath);
    Function<CodeEditor, EditorLanguage> languageProvider = languageMap.get(extension);
    if (languageProvider != null) {
      return languageProvider.apply(editor);
    }
    return null;
  }

  public void detectAndSetLanguage(CodeEditor editor, String filePath) {
    EditorLanguage language = detectLanguageOnly(filePath, editor);
    if (language != null) {
      editor.setEditorLanguage(language);
    }
  }

  private String getFileExtension(String filePath) {
    int lastDot = filePath.lastIndexOf('.');
    if (lastDot == -1) return "";
    return filePath.substring(lastDot).toLowerCase();
  }
}