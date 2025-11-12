package controller.parser;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.Command;
import calendar.controller.Parser;
import calendar.controller.parser.CreateCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test CreateCommandParser.
 */
public class CreateCommandParserTest {
  private Parser parser;

  /**
   * Initializes given fields before every test.
   */
  @Before
  public void setUp() {
    parser = new CreateCommandParser();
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
}
