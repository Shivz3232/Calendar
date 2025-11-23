package controller.textual.parser;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;

import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.EditCalendarCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * A JUnit test class to test the EditCalendarCommandParser.
 */
public class EditCalendarCommandParserTest {
  private Parser parser;

  /**
   * Sets up the parser variable with an instance of EditCalendarCommandParser.
   */
  @Before
  public void setUp() {
    this.parser = new EditCalendarCommandParser();
  }

  @Test
  public void parseValidRenameCommand() {
    Readable input = new StringReader("--name Work --property name Work_2026");
    assertNotNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void parseValidTimezoneCommand() {
    Readable input = new StringReader("--name Work --property timezone America/New_York");
    assertNotNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void parseInvalidProperty() {
    Readable input = new StringReader("--name Work --property color blue");
    assertThrows(IllegalArgumentException.class,
        () -> parser.parse(new Scanner(input)));
  }

  @Test
  public void parseInvalidTimezoneFormat() {
    Readable input = new StringReader("--name Work --property timezone InvalidZone");
    assertThrows(IllegalArgumentException.class,
        () -> parser.parse(new Scanner(input)));
  }

  @Test
  public void parseInvalidFormat() {
    Readable input = new StringReader("--nameOnly Work");
    assertThrows(IllegalArgumentException.class,
        () -> parser.parse(new Scanner(input)));
  }

  @Test
  public void parseEmptyInputReturnsNull() {
    Readable input = new StringReader("");
    assertThrows(IllegalArgumentException.class,
        () -> parser.parse(new Scanner(input)));
  }
}
