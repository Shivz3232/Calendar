package controller.parser;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.controller.IParser;
import calendar.controller.parser.CreateCommandParser;
import java.io.StringReader;
import java.util.Scanner;
import org.junit.Before;
import org.junit.Test;

public class CreateCommandParserTest {
  private IParser parser;

  @Before
  public void setUp() {
    parser = new CreateCommandParser();
  }

  @Test
  public void testMalformedCommand() {
    Readable input = new StringReader("events from 2025-01-01T00:00 to 2025-01-02T00:00\n");
    assertNull(parser.parse(new Scanner(input)));
  }

  @Test
  public void testDuplicateWeekdays() {
    Readable input = new StringReader("event A on 2025-01-01 repeats MM for 3 times\n");
    try {
      parser.parse(new Scanner(input));
      assert false;
    } catch(IllegalArgumentException e) {
      assert true;
    } catch(Exception e) {
      assert false;
    }
  }

  @Test
  public void testAllWeekdays() {
    Readable input = new StringReader("event A on 2025-01-01 repeats UMTWRFS for 3 times\n");
    assertNotNull(parser.parse(new Scanner(input)));
  }
}
