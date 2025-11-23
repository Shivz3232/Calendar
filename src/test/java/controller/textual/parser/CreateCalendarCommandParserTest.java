package controller.textual.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.CreateCalendarCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the CreateCalendarCommandParser.
 */
public class CreateCalendarCommandParserTest {
  private Parser parser;

  /**
   * Sets up the parser variable with an instance of CreateCalendarCommandParser.
   */
  @Before
  public void setUp() {
    this.parser = new CreateCalendarCommandParser();
  }

  @Test
  public void parseInvalidInput() {
    Readable input = new StringReader("sodfj");
    assertNull(parser.parse(new Scanner(input)));
  }
}
