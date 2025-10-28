package controller.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.IParser;
import calendar.controller.parser.PrintCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

public class PrintCommandParserTest {
  private IParser parser;

  @Before
  public void setUp() {
    parser = new PrintCommandParser(new StringBuilder());
  }

  @Test
  public void testMalformedCommand() {
    Readable input = new StringReader("evants on 2025-10-25\n");
    assertNull(parser.parse(new Scanner(input)));
  }
}
