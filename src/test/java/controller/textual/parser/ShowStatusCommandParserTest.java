package controller.textual.parser;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.textual.Command;
import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.ShowStatusCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test ShowStatusCommandParser.
 */
public class ShowStatusCommandParserTest {
  private Parser parser;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    parser = new ShowStatusCommandParser();
  }

  @Test
  public void testParseValidShowStatusCommand() {
    Readable input = new StringReader("status on 2025-05-05T10:00\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseShowStatusWithDifferentTime() {
    Readable input = new StringReader("status on 2025-12-25T23:59\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testMalformedCommandMissingOn() {
    Readable input = new StringReader("status 2025-05-05T10:00\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandInvalidDateFormat() {
    Readable input = new StringReader("status on 2025/05/05T10:00\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandMissingTime() {
    Readable input = new StringReader("status on 2025-05-05\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandWrongKeyword() {
    Readable input = new StringReader("show status on 2025-05-05T10:00\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandExtraText() {
    Readable input = new StringReader("status on 2025-05-05T10:00 extra\n");
    assertNull(parser.parse(new Scanner(input)));
  }
}