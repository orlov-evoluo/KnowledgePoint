package knowledgepoint.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;

@Controller
public class PageController {

  static final LocalDate UNTIL = LocalDate.of(2027, 1, 15);
  private static final ZoneId MOSCOW = ZoneId.of("Europe/Moscow");
  private static final String STYLE = "new-year.css";
  private static final String SEASONAL_ICON = "favicon-new-year.svg";
  private static final String LINK = "<link rel=\"stylesheet\" href=\"/new-year.css\">";

  private final Path page;

  public PageController(@Value("${knowledgepoint.page}") String page) {
    this.page = Path.of(page);
  }

  @GetMapping("/")
  public ResponseEntity<String> index() throws IOException {
    return html(page);
  }

  @GetMapping("/analytics")
  public ResponseEntity<String> analytics() throws IOException {
    return html(sibling("analytics.html"));
  }

  @GetMapping("/schedule")
  public ResponseEntity<String> schedule() throws IOException {
    return html(sibling("schedule.html"));
  }

  @GetMapping("/plan")
  public ResponseEntity<String> plan() throws IOException {
    return html(sibling("plan.html"));
  }

  @GetMapping("/login")
  public ResponseEntity<String> login() throws IOException {
    return html(sibling("login.html"));
  }

  @GetMapping("/favicon.svg")
  public ResponseEntity<String> favicon() throws IOException {
    Path file = sibling("favicon.svg");
    Path seasonal = sibling(SEASONAL_ICON);
    if (active(sibling(STYLE), LocalDate.now(MOSCOW)) && Files.isRegularFile(seasonal)) {
      file = seasonal;
    }
    if (!Files.isRegularFile(file)) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok()
        .contentType(MediaType.valueOf("image/svg+xml"))
        .body(Files.readString(file));
  }

  @GetMapping("/new-year.css")
  public ResponseEntity<String> newYearCss() throws IOException {
    Path file = sibling(STYLE);
    if (!Files.isRegularFile(file)) {
      return ResponseEntity.notFound().build();
    }
    return ResponseEntity.ok()
        .contentType(new MediaType("text", "css", StandardCharsets.UTF_8))
        .body(Files.readString(file));
  }

  static boolean active(Path css, LocalDate today) {
    return Files.isRegularFile(css) && today.isBefore(UNTIL);
  }

  private Path sibling(String name) {
    return page.getParent() == null ? Path.of(name) : page.getParent().resolve(name);
  }

  private ResponseEntity<String> html(Path file) throws IOException {
    if (!Files.isRegularFile(file)) {
      return ResponseEntity.status(500)
          .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
          .body("page missing");
    }
    String body = Files.readString(file);
    if (active(sibling(STYLE), LocalDate.now(MOSCOW))) {
      body = body.replace("</head>", LINK + "</head>");
    }
    return ResponseEntity.ok()
        .contentType(new MediaType("text", "html", StandardCharsets.UTF_8))
        .body(body);
  }
}
