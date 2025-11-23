package controller.textual.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.CopyEventCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the CopyEventCommandParser.
 */
public class CopyEventCommandParserTest {
  private Parser parser;

  /**
   * Initializes given fields before every test.
   */
  @Before
  public void setUp() {
    parser = new CopyEventCommandParser();
  }

  @Test
  public void testMalformedCommand() {
    Readable input = new StringReader("evants from 2025-01-01T00:00 to 2025-01-02T00:00\n");
    assertNull(parser.parse(new Scanner(input)));
  }
}
