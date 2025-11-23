package controller.textual.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.PrintCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test PrintCommandParser.
 */
public class PrintCommandParserTest {
  private Parser parser;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    parser = new PrintCommandParser();
  }

  @Test
  public void testMalformedCommand() {
    Readable input = new StringReader("evants on 2025-10-25\n");
    assertNull(parser.parse(new Scanner(input)));
  }
}
