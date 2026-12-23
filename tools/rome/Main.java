import com.rometools.rome.feed.synd.*;
import com.rometools.rome.io.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import org.jsoup.Jsoup;

// For each file in the directory given: "<file> ERROR" when Rome can't read it, else one line per
// entry, "<file> <i> <field>=<base64>...", with the fields rss2mcp read from Rome: uri, link,
// title (as text), published and updated (epoch ms), author, categories (joined by U+001F),
// description and contents (as text, contents joined by a blank line).
public class Main {
  static String b64(String s) { return Base64.getEncoder().encodeToString((s == null ? "" : s).getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
  static String plain(String html) { return html == null ? "" : Jsoup.parse(html).text(); }
  static String trim(String s) { return s == null ? "" : s.trim(); }
  public static void main(String[] args) throws Exception {
    List<Path> files = new ArrayList<>();
    try (var s = Files.list(Path.of(args[0]))) { s.sorted().forEach(files::add); }
    for (Path p : files) {
      String name = p.getFileName().toString();
      SyndFeed feed;
      try (XmlReader reader = new XmlReader(new ByteArrayInputStream(Files.readAllBytes(p)))) {
        SyndFeedInput input = new SyndFeedInput();
        input.setAllowDoctypes(true);
        feed = input.build(reader);
      } catch (Exception e) {
        System.out.println(name + " ERROR");
        continue;
      }
      System.out.println(name + " FEED title=" + b64(plain(feed.getTitle())));
      int i = 0;
      for (SyndEntry e : feed.getEntries()) {
        String cats = e.getCategories().stream().map(c -> trim(c.getName())).filter(c -> !c.isEmpty()).collect(Collectors.joining("\u001f"));
        String contents = e.getContents().stream().map(c -> plain(c.getValue())).filter(c -> !c.isEmpty()).collect(Collectors.joining("\n\n"));
        System.out.println(name + " " + (i++)
          + " uri=" + b64(trim(e.getUri()))
          + " link=" + b64(trim(e.getLink()))
          + " title=" + b64(plain(e.getTitle()))
          + " published=" + b64(e.getPublishedDate() == null ? "" : String.valueOf(e.getPublishedDate().getTime()))
          + " updated=" + b64(e.getUpdatedDate() == null ? "" : String.valueOf(e.getUpdatedDate().getTime()))
          + " author=" + b64(trim(e.getAuthor()))
          + " categories=" + b64(cats)
          + " description=" + b64(e.getDescription() == null ? "" : plain(e.getDescription().getValue()))
          + " contents=" + b64(contents));
      }
    }
  }
}
