import java.io.*;
import java.lang.reflect.*;

/**
 * Testes para HtmlAnalyzer.
 *
 * Para executar:
 * 1. Clique no ícone de play (▶) ao lado de cada teste
 * 2. Ou clique com botão direito -> "Run Tests with Coverage"
 */
public class HtmlAnalyzerTest {

  private static int passed = 0;
  private static int failed = 0;

  public static void main(String[] args) {
    System.out.println("=== Executando Testes ===\n");

    // Testes de findDeepestText
    testDeepestTextSimple();
    testDeepestTextMultipleLevels();
    testDeepestTextSameDepth();
    testDeepestTextEmpty();

    // Testes de HTML malformado
    testMalformedUnclosedTag();
    testMalformedMismatchedTags();
    testMalformedExtraClosingTag();
    testMalformedTagWithAttributes();

    // Testes de tags
    testIsOpeningTag();
    testIsClosingTag();
    testParseOpeningTag();
    testParseClosingTag();

    // Teste de integração com URL real
    testRealUrl();

    System.out.println("\n=== Resultado ===");
    System.out.println("[OK] Passou: " + passed);
    System.out.println("[ERRO] Falhou: " + failed);
    System.out.println("Total: " + (passed + failed));
  }

  // ============ TESTES DE findDeepestText ============

  static void testDeepestTextSimple() {
    // html > head > title = 3 niveis (mais profundo)
    // html > body = 2 niveis
    String html = "<html>\n<head>\n<title>\nEste e o titulo.\n</title>\n</head>\n<body>\nEste e o corpo.\n</body>\n</html>";
    String result = invokeFindDeepestText(html);
    assertEqual("Texto mais profundo (html>head>title = 3 niveis)", "Este e o titulo.", result);
  }

  static void testDeepestTextMultipleLevels() {
    // a > b > c > d = 4 niveis
    String html = "<a>\n<b>\n<c>\n<d>\nMais profundo\n</d>\n</c>\n</b>\n</a>";
    String result = invokeFindDeepestText(html);
    assertEqual("4 niveis de profundidade (a>b>c>d)", "Mais profundo", result);
  }

  static void testDeepestTextSameDepth() {
    // Se dois textos estao no mesmo nivel, retorna o primeiro
    String html = "<html>\n<div>\nPrimeiro\n</div>\n<div>\nSegundo\n</div>\n</html>";
    String result = invokeFindDeepestText(html);
    assertEqual("Mesma profundidade: retorna PRIMEIRO", "Primeiro", result);
  }

  static void testDeepestTextEmpty() {
    String result = invokeFindDeepestText("");
    assertEqual("HTML vazio", null, result);
  }

  // ============ TESTES DE HTML MALFORMADO (BONUS) ============

  static void testMalformedUnclosedTag() {
    // <div> aberta mas nao fechada
    String html = "<html>\n<div>\nTexto\n</html>";
    String result = invokeFindDeepestText(html);
    assertEqual("Tag <div> nao fechada", null, result);
  }

  static void testMalformedMismatchedTags() {
    // Abre <div> mas fecha </span>
    String html = "<html>\n<div>\nTexto\n</span>\n</html>";
    String result = invokeFindDeepestText(html);
    assertEqual("Tags diferentes: <div> fechada com </span>", null, result);
  }

  static void testMalformedExtraClosingTag() {
    // </div> extra sem abertura
    String html = "<html>\nTexto\n</html>\n</div>";
    String result = invokeFindDeepestText(html);
    assertEqual("Tag </div> extra sem abertura", null, result);
  }

  static void testMalformedTagWithAttributes() {
    // Tags com atributos sao tratadas como texto (invalidas)
    String html = "<html>\n<a href=\"link\">\nTexto\n</a>\n</html>";
    String result = invokeFindDeepestText(html);
    assertEqual("Tag com atributo <a href=...> (invalida)", null, result);
  }

  // ============ TESTES DE isOpeningTag ============

  static void testIsOpeningTag() {
    assertEqual("isOpeningTag <div>", true, invokeIsOpeningTag("<div>"));
    assertEqual("isOpeningTag </div>", false, invokeIsOpeningTag("</div>"));
    assertEqual("isOpeningTag <a href>", false, invokeIsOpeningTag("<a href=\"x\">"));
    assertEqual("isOpeningTag texto", false, invokeIsOpeningTag("texto"));
    assertEqual("isOpeningTag vazio", false, invokeIsOpeningTag(""));
  }

  // ============ TESTES DE isClosingTag ============

  static void testIsClosingTag() {
    assertEqual("isClosingTag </div>", true, invokeIsClosingTag("</div>"));
    assertEqual("isClosingTag <div>", false, invokeIsClosingTag("<div>"));
    assertEqual("isClosingTag texto", false, invokeIsClosingTag("texto"));
  }

  // ============ TESTES DE parseOpeningTag ============

  static void testParseOpeningTag() {
    assertEqual("parseOpeningTag <div>", "div", invokeParseOpeningTag("<div>"));
    assertEqual("parseOpeningTag <a>", "a", invokeParseOpeningTag("<a>"));
    assertEqual("parseOpeningTag <>", null, invokeParseOpeningTag("<>"));
  }

  // ============ TESTES DE parseClosingTag ============

  static void testParseClosingTag() {
    assertEqual("parseClosingTag </div>", "div", invokeParseClosingTag("</div>"));
    assertEqual("parseClosingTag </a>", "a", invokeParseClosingTag("</a>"));
    assertEqual("parseClosingTag </>", null, invokeParseClosingTag("</>"));
  }

  // ============ TESTE DE INTEGRACAO ============

  static void testRealUrl() {
    System.out.println("----------------------------------------");
    System.out.println("Teste: testRealUrl (URL real do desafio)");
    System.out.println("  URL: http://hiring.axreng.com/internship/example1.html");
    try {
      // Captura o output do main
      PrintStream originalOut = System.out;
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      System.setOut(new PrintStream(baos));

      HtmlAnalyzer.main(new String[]{"http://hiring.axreng.com/internship/example1.html"});

      System.setOut(originalOut);
      String output = baos.toString().trim();

      System.out.println("  Esperado: \"This is the title.\"");
      System.out.println("  Obtido:   \"" + output + "\"");

      if ("This is the title.".equals(output)) {
        System.out.println("  Status:   [OK] PASSOU");
        passed++;
      } else {
        System.out.println("  Status:   [ERRO] FALHOU");
        failed++;
      }
    } catch (Exception e) {
      System.out.println("  Status:   [ERRO] FALHOU - Excecao: " + e.getMessage());
      failed++;
    }
  }

  // ============ MÉTODOS AUXILIARES (Reflection) ============

  private static String invokeFindDeepestText(String html) {
    try {
      Method method = HtmlAnalyzer.class.getDeclaredMethod("findDeepestText", String.class);
      method.setAccessible(true);
      return (String) method.invoke(null, html);
    } catch (Exception e) {
      throw new RuntimeException("Erro ao invocar findDeepestText", e);
    }
  }

  private static boolean invokeIsOpeningTag(String line) {
    try {
      Method method = HtmlAnalyzer.class.getDeclaredMethod("isOpeningTag", String.class);
      method.setAccessible(true);
      return (Boolean) method.invoke(null, line);
    } catch (Exception e) {
      throw new RuntimeException("Erro ao invocar isOpeningTag", e);
    }
  }

  private static boolean invokeIsClosingTag(String line) {
    try {
      Method method = HtmlAnalyzer.class.getDeclaredMethod("isClosingTag", String.class);
      method.setAccessible(true);
      return (Boolean) method.invoke(null, line);
    } catch (Exception e) {
      throw new RuntimeException("Erro ao invocar isClosingTag", e);
    }
  }

  private static String invokeParseOpeningTag(String line) {
    try {
      Method method = HtmlAnalyzer.class.getDeclaredMethod("parseOpeningTag", String.class);
      method.setAccessible(true);
      return (String) method.invoke(null, line);
    } catch (Exception e) {
      throw new RuntimeException("Erro ao invocar parseOpeningTag", e);
    }
  }

  private static String invokeParseClosingTag(String line) {
    try {
      Method method = HtmlAnalyzer.class.getDeclaredMethod("parseClosingTag", String.class);
      method.setAccessible(true);
      return (String) method.invoke(null, line);
    } catch (Exception e) {
      throw new RuntimeException("Erro ao invocar parseClosingTag", e);
    }
  }

  // ============ ASSERTIONS ============

  private static void assertEqual(String testName, Object expected, Object actual) {
    System.out.println("----------------------------------------");
    System.out.println("Teste: " + testName);
    System.out.println("  Esperado: " + formatValue(expected));
    System.out.println("  Obtido:   " + formatValue(actual));

    if ((expected == null && actual == null) || (expected != null && expected.equals(actual))) {
      System.out.println("  Status:   [OK] PASSOU");
      passed++;
    } else {
      System.out.println("  Status:   [ERRO] FALHOU");
      failed++;
    }
  }

  private static String formatValue(Object value) {
    if (value == null) {
      return "null (HTML malformado)";
    }
    return "\"" + value + "\"";
  }
}
