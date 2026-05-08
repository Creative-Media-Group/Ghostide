/**
 * Comment by ghost ide
 *
 * @author: Ninjacoder
 */
package ir.ninjacoder.ghostide.core.spell;

public class SpellOfflineWord {

  private int id;
  private String word;
  private int frequency;
  private String locale;

  public SpellOfflineWord() {}

  public SpellOfflineWord(String word, int frequency, String locale) {
    this.word = word;
    this.frequency = frequency;
    this.locale = locale;
  }

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getWord() {
    return word;
  }

  public void setWord(String word) {
    this.word = word;
  }

  public int getFrequency() {
    return frequency;
  }

  public void setFrequency(int frequency) {
    this.frequency = frequency;
  }

  public String getLocale() {
    return locale;
  }

  public void setLocale(String locale) {
    this.locale = locale;
  }
}
