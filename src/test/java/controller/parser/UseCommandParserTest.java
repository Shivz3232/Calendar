package controller.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.Parser;
import calendar.controller.parser.UseCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

public class UseCommandParserTest {
  private Parser parser;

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
