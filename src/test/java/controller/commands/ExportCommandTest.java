package controller.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.ICommand;
import calendar.controller.commands.ExportCommand;
import calendar.model.IModel;
import calendar.model.Model;
import calendar.view.IView;
import calendar.view.View;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import org.junit.Before;
import org.junit.Test;
import org.testng.reporters.Files;

public class ExportCommandTest {
  private IModel model;
  private IView view;

  @Before
  public void setUp() {
    model = new Model();
    model.createEvent(builder -> {
      builder.subject("\"")
          .startsAt(LocalDateTime.parse("2018-01-01T00:00:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T00:00:00"));
    });

    model.createEvent(builder -> {
      builder.subject(",")
          .startsAt(LocalDateTime.parse("2018-01-01T00:00:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T00:00:00"));
    });

    model.createEvent(builder -> {
      builder.subject("\n")
          .startsAt(LocalDateTime.parse("2018-01-01T00:00:00"))
          .endsAt(LocalDateTime.parse("2018-02-01T00:00:00"));
    });

    view = new View(new StringBuilder());
  }

  @Test
  public void testInvalidPath() {
    ICommand command = new ExportCommand("invalid/path\0name.csv");

    try {
      command.execute(model, view);
    } catch (IllegalArgumentException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testEscapeCharacters() {
    ICommand command = new ExportCommand("tmp/escapeChars.csv");

    try {
      command.execute(model, view);
    } catch (IllegalStateException e) {
      assert false;
    }

    try {
      String content = Files.readFile(new File("tmp/escapeChars.csv"));
      assertEquals(
          "Subject,Description,Start Date,Start Time,End Date,End Time\n" +
              "\"\"\"\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n" +
              "\",\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n" +
              "\"\n\",,01/01/2018,12:00 AM,01/02/2018,12:00 AM\n",
          content
      );
    } catch (Exception e) {
      assert false;
    }
  }

  @Test
  public void testIOException() {
    class TestExportCommand extends ExportCommand{
      public TestExportCommand(String filePath) {
        super(filePath);
      }

      @Override
      protected BufferedWriter newWriter(String filePath) {
        return new BufferedWriter(new Writer() {
          @Override
          public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("Simulated IO Error");
          }

          @Override
          public void flush() throws IOException {
            // no-op
          }

          @Override
          public void close() throws IOException {
            // no-op
          }
        });
      }
    }
    ICommand command = new TestExportCommand("tmp/escapeChars.csv");

    try {
      command.execute(model, view);
      assert false;
    } catch (IllegalStateException e) {
      assert true;
    } catch (Exception e) {
      assert false;
    }
  }
}
