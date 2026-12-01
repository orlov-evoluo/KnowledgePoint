package knowledgepoint.web;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewYearThemeTest {

  @TempDir
  Path dir;

  @Test
  void themeFollowsTheFileAndTheDeadline() throws IOException {
    Path css = dir.resolve("new-year.css");

    assertFalse(PageController.active(css, LocalDate.of(2026, 12, 1)));

    Files.writeString(css, "body{}");
    assertFalse(PageController.active(css, LocalDate.of(2027, 1, 15)));
    assertFalse(PageController.active(css, LocalDate.of(2027, 1, 16)));
    assertTrue(PageController.active(css, LocalDate.of(2026, 12, 1)));
    assertTrue(PageController.active(css, LocalDate.of(2027, 1, 14)));
  }
}
