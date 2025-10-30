package util;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.util.PickReadable;
import java.io.PrintStream;
import org.junit.Test;

/**
 * Test class to test PickReadableTest.
 */
public class PickReadableTest {
  @Test
  public void testInvalidArgs() {
    new PickReadable();

    assertNull(PickReadable.load(new String[0]));

    String[] args = {"--moe", "interactive"};
    assertNull(PickReadable.load(args));

    args = new String[] {"--mode", "inturactive"};
    assertNull(PickReadable.load(args));

    args = new String[] {"--mode", "hedless", "commands.txt"};
    assertNull(PickReadable.load(args));

    args = new String[] {"--moe", "headless", "commands.txt"};
    assertNull(PickReadable.load(args));
  }

  @Test
  public void testInteractive() {
    String[] args = {"--mode", "interactive"};
    assertNotNull(PickReadable.load(args));
  }

  @Test
  public void testHeadless() {
    String[] args = {"--mode", "headless", "res/commands.txt"};
    assertNotNull(PickReadable.load(args));
  }

  @Test
  public void testInvalidPath() {
    String[] args = {"--mode", "headless", "\0name.txt"};
    assertNull(PickReadable.load(args));
  }
}
