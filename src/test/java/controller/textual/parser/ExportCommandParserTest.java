package controller.textual.parser;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.textual.Command;
import calendar.controller.textual.Parser;
import calendar.controller.textual.commands.CsvExportCommand;
import calendar.controller.textual.parser.ExportCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class to test ExportCommandParser.
 */
public class ExportCommandParserTest {
  private Parser parser;

  /**
   * Initializes these fields before every test.
   */
  @Before
  public void setUp() {
    parser = new ExportCommandParser();
  }

  @Test
  public void testMalformedCommand() {
    Readable input = new StringReader("expart\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testExportToIcal() {
    Readable input = new StringReader("export cal test.ics");
    assertNotNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testValidCommand() {
    Readable input = new StringReader("cal output.csv\n");
    Command command = parser.parse(new Scanner(input));
    assertNotNull(command);
    if (command instanceof CsvExportCommand) {
      assert true;
    } else {
      assert false;
    }
  }
}
