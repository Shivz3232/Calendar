package controller.textual.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.CreateEventCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the CreateEventCommandParser.
 */
public class CreateEventCommandParserTest {
  private Parser parser;

  /**
   * Sets up the parser variable with an instance of CreateEventCommandParser.
   */
  @Before
  public void setUp() {
    parser = new CreateEventCommandParser();
  }

  @Test
  public void testInvalidInput() {
    Readable input = new StringReader("sodfj");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testDuplicateWeekdays() {
    Readable input = new StringReader("event A on 2025-01-01 repeats MM for 3 times\n");
    try {
      parser.parse(new Scanner(input));
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }
}
