import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Analisador de HTML que encontra o texto no nível mais profundo da estrutura.
 * Requisitos:
 * - Cada linha pode ser: tag de abertura, tag de fechamento ou texto
 * - Tags não possuem atributos
 * - Retorna o texto mais profundo (primeiro se houver empate)
 */
public class HtmlAnalyzer {

  private static final String URL_CONNECTION_ERROR = "URL connection error";
  private static final String MALFORMED_HTML = "malformed HTML";
  private static final int CONNECTION_TIMEOUT = 5000;
  private static final int READ_TIMEOUT = 5000;

  /**
   * Ponto de entrada do programa.
   *
   * @param args Array contendo a URL a ser analisada
   */
  public static void main(String[] args) {
    if (args == null || args.length == 0) {
      System.out.println(URL_CONNECTION_ERROR);
      return;
    }

    String urlString = args[0];
    String html = fetchHtmlContent(urlString);

    if (html == null) {
      System.out.println(URL_CONNECTION_ERROR);
      return;
    }

    String result = findDeepestText(html);

    if (result == null) {
      System.out.println(MALFORMED_HTML);
    } else {
      System.out.println(result);
    }
  }

  /**
   * Baixa o conteúdo HTML de uma URL.
   *
   * @param urlString URL a ser acessada
   * @return Conteúdo HTML como String, ou null em caso de erro
   */
  private static String fetchHtmlContent(String urlString) {
    HttpURLConnection connection = null;

    try {
      URI uri = new URI(urlString);
      connection = (HttpURLConnection) uri.toURL().openConnection();
      connection.setRequestMethod("GET");
      connection.setConnectTimeout(CONNECTION_TIMEOUT);
      connection.setReadTimeout(READ_TIMEOUT);

      int responseCode = connection.getResponseCode();
      if (responseCode < 200 || responseCode >= 300) {
        return null;
      }

      try (BufferedReader reader = new BufferedReader(
              new InputStreamReader(connection.getInputStream()))) {
        StringBuilder content = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
          content.append(line).append("\n");
        }

        return content.toString();
      }

    } catch (Exception e) {
      return null;
    } finally {
      if (connection != null) {
        connection.disconnect();
      }
    }
  }

  /**
   * Encontra o texto no nível mais profundo da estrutura HTML.
   *
   * @param html Conteúdo HTML a ser analisado
   * @return Texto mais profundo, ou null se HTML for malformado
   */
  private static String findDeepestText(String html) {
    if (html == null || html.isEmpty()) {
      return null;
    }

    Deque<String> tagStack = new ArrayDeque<>();
    String[] lines = html.split("\n");
    String deepestText = "";
    int maxDepth = -1;

    for (String rawLine : lines) {
      String line = rawLine.trim();

      if (line.isEmpty()) {
        continue;
      }

      String result = processLine(line, tagStack);
      if (result == null) {
        return null; // HTML malformado
      }

      if (!result.isEmpty()) {
        int currentDepth = tagStack.size();
        if (currentDepth > maxDepth) {
          maxDepth = currentDepth;
          deepestText = result;
        }
      }
    }

    // Retorna null se: tags não fechadas OU nenhum texto encontrado
    return tagStack.isEmpty() && !deepestText.isEmpty() ? deepestText : null;
  }

  /**
   * Processa uma linha do HTML.
   *
   * @param line Linha a ser processada
   * @param tagStack Pilha de tags abertas
   * @return String vazia se for tag, texto se for conteúdo, null se inválido
   */
  private static String processLine(String line, Deque<String> tagStack) {
    if (isOpeningTag(line)) {
      return processOpeningTag(line, tagStack);
    }
    if (isClosingTag(line)) {
      return processClosingTag(line, tagStack);
    }
    return line; // É texto
  }

  /**
   * Processa uma tag de abertura.
   */
  private static String processOpeningTag(String line, Deque<String> tagStack) {
    String tagName = parseOpeningTag(line);
    if (tagName == null) {
      return null;
    }
    tagStack.push(tagName);
    return "";
  }

  /**
   * Processa uma tag de fechamento.
   */
  private static String processClosingTag(String line, Deque<String> tagStack) {
    String tagName = parseClosingTag(line);
    if (tagName == null || tagStack.isEmpty()) {
      return null;
    }
    if (!tagStack.peek().equals(tagName)) {
      return null;
    }
    tagStack.pop();
    return "";
  }

  /**
   * Verifica se a linha é uma tag de abertura.
   * Formato esperado: <tagname> (apenas letras e números, sem atributos)
   *
   * @param line Linha a ser verificada
   * @return true se for tag de abertura válida
   */
  private static boolean isOpeningTag(String line) {
    if (!line.startsWith("<") || !line.endsWith(">") || line.startsWith("</")) {
      return false;
    }

    // Extrai o conteúdo entre < e >
    String content = line.substring(1, line.length() - 1);

    // Valida que contém apenas caracteres válidos para nome de tag
    // Tags não podem ter espaços (atributos) ou caracteres especiais
    return !content.isEmpty() && content.matches("[a-zA-Z][a-zA-Z0-9]*");
  }

  /**
   * Verifica se a linha é uma tag de fechamento.
   * Formato esperado: </tagname> (apenas letras e números)
   *
   * @param line Linha a ser verificada
   * @return true se for tag de fechamento válida
   */
  private static boolean isClosingTag(String line) {
    if (!line.startsWith("</") || !line.endsWith(">")) {
      return false;
    }

    // Extrai o conteúdo entre </ e >
    String content = line.substring(2, line.length() - 1);

    // Valida que contém apenas caracteres válidos para nome de tag
    return !content.isEmpty() && content.matches("[a-zA-Z][a-zA-Z0-9]*");
  }

  /**
   * Extrai o nome da tag de uma tag de abertura.
   * Entrada: <tagname>
   * Saída: tagname
   *
   * @param line Linha contendo a tag de abertura
   * @return Nome da tag, ou null se inválido
   */
  private static String parseOpeningTag(String line) {
    if (line.length() < 3) { // Mínimo: <a>
      return null;
    }

    String tagName = line.substring(1, line.length() - 1); // Remove < e >

    if (tagName.isEmpty()) {
      return null;
    }

    return tagName;
  }

  /**
   * Extrai o nome da tag de uma tag de fechamento.
   * Entrada: </tagname>
   * Saída: tagname
   *
   * @param line Linha contendo a tag de fechamento
   * @return Nome da tag, ou null se inválido
   */
  private static String parseClosingTag(String line) {
    if (line.length() < 4) { // Mínimo: </a>
      return null;
    }

    String tagName = line.substring(2, line.length() - 1); // Remove </ e >

    if (tagName.isEmpty()) {
      return null;
    }

    return tagName;
  }
}
