package util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import calendar.util.PathObj;
import calendar.util.PickReadable;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.file.Files;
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
    assertNotNull(MockPickReadable.load(args));
  }

  @Test
  public void testInvalidPath() {
    MockPickReadable x = new MockPickReadable();

    String[] args = {"--mode", "headless", "\0name.txt"};
    assertNull(x.load(args));
    assertEquals("", x.deafultOutput());
  }

  private static class MockPickReadable extends PickReadable {
    private static MockPrintStream out = new MockPrintStream(System.out);

    protected static Readable newFileReader(String filePath) throws IOException {
      return new StringReader("");
    }

    protected static PrintStream getDefaultWriter() {
      return out;
    }

    public String deafultOutput() {
      return out.output.toString();
    }
  }

  private static class MockPrintStream extends PrintStream {
    public Appendable output;

    public MockPrintStream(OutputStream out) {
      super(out);

      output = new StringBuilder();
    }

    @Override
    public void println(String x) {
      try {
        output.append(x);
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
  }
}
