package controller.textual.parser;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.textual.Command;
import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.EditCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test EditCommandParser.
 */
public class EditCommandParserTest {
  private Parser parser;

  /**
   * Initializes given fields before every test.
   */
  @Before
  public void setUp() {
    parser = new EditCommandParser();
  }

  @Test
  public void testMalformedCommand() {
    Readable input = new StringReader("evants from 2025-01-01T00:00 to 2025-01-02T00:00"
        + System.lineSeparator());
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommand2() {
    Readable input = new StringReader("");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void parseCalendarDelegates_success() {
    Readable input = new StringReader("calendar --name Work --property name Work_2026"
                                      + System.lineSeparator());
    Command cmd = parser.parse(new Scanner(input));
    assertNotNull(cmd);
  }

}
