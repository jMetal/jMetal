package org.uma.jmetal.lab.experiment.util;

/** Conversion of plain text, such as the tag of an algorithm, to the text of a LaTeX document. */
public final class LatexText {

  private LatexText() {}

  /**
   * Escapes the characters that have a special meaning in LaTeX.
   *
   * @param text the plain text
   * @return the LaTeX code that prints the text
   */
  public static String escape(String text) {
    StringBuilder result = new StringBuilder();
    for (char character : text.toCharArray()) {
      switch (character) {
        case '_', '%', '&', '#', '$', '{', '}' -> result.append('\\').append(character);
        case '\\' -> result.append("\\textbackslash{}");
        case '~' -> result.append("\\textasciitilde{}");
        case '^' -> result.append("\\textasciicircum{}");
        default -> result.append(character);
      }
    }
    return result.toString();
  }
}
