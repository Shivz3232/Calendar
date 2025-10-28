package controller.parser;

import static org.junit.Assert.assertNull;

import calendar.controller.IParser;
import calendar.controller.parser.ExportCommandParser;
import calendar.controller.parser.PrintCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

public class ExportCommandParserTest {
  private IParser parser;

  @Before
  public void setUp() {
    parser = new ExportCommandParser();
  }

  @Test
  public void testMalformedCommand() {
    Readable input = new StringReader("expart\n");
    assertNull(parser.parse(new Scanner(input)));
  }
}
