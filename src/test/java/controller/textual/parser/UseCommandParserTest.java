package controller.textual.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.textual.Parser;
import calendar.controller.textual.parser.UseCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the UseCommandParser.
 */
public class UseCommandParserTest {
  private Parser parser;

  /**
   * Sets up the parser variable with an instance of CreateEventCommandParser.
   */
  @Before
  public void setUp() {
    this.parser = new UseCommandParser();
  }

  @Test
  public void parseInvalidInput() {
    Readable input = new StringReader("sodfj");
    assertNull(parser.parse(new Scanner(input)));
  }
}
