package controller.parser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.Command;
import calendar.controller.Parser;
import calendar.controller.parser.EditEventCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test EditCommandParser.
 */
public class EditEventCommandParserTest {
  private Parser parser;

  /**
   * Initializes given fields before every test.
   */
  @Before
  public void setUp() {
    parser = new EditEventCommandParser();
  }

  @Test
  public void testParseEditEventCommand() {
    Readable input = new StringReader(
        "event subject Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with Important Meeting\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditEventsCommand() {
    Readable input = new StringReader(
        "events subject Meeting from 2025-05-05T10:00 with Important Meeting\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditSeriesCommand() {
    Readable input = new StringReader(
        "series subject Meeting from 2025-05-05T10:00 with Important Meeting\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditStartTime() {
    Readable input = new StringReader(
        "event start Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with 2025-05-05T10:30\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditEndTime() {
    Readable input = new StringReader(
        "event end Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with 2025-05-05T11:30\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditDescription() {
    Readable input = new StringReader(
        "event description Meeting from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 with New description\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testParseEditWithQuotedSubject() {
    Readable input = new StringReader(
        "event subject \"Team Meeting\" from 2025-05-05T10:00 "
            + "to 2025-05-05T11:00 with \"Sprint Planning\"\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
  }

  @Test
  public void testMalformedCommandMissingWith() {
    Readable input = new StringReader(
        "event subject Meeting from 2025-05-05T10:00 to 2025-05-05T11:00\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandMissingFrom() {
    Readable input = new StringReader(
        "event subject Meeting to 2025-05-05T11:00 with Important\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandInvalidProperty() {
    Readable input = new StringReader(
        "event invalidprop Meeting from 2025-05-05T10:00 to 2025-05-05T11:00 with Value\n");

    try {
      parser.parse(new Scanner(input));
    } catch (IllegalArgumentException e) {
      assertEquals("Invalid property: invalidprop", e.getMessage());
    }
  }

  @Test
  public void testMalformedCommandInvalidDateFormat() {
    Readable input = new StringReader(
        "event subject Meeting from 2025/05/05T10:00 to 2025-05-05T11:00 with Important\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testMalformedCommandMissingTo() {
    Readable input = new StringReader(
        "event subject Meeting from 2025-05-05T10:00 with Important\n");
    assertNull(parser.parse(new Scanner(input)));
  }
}