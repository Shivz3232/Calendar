package controller;

import static org.junit.Assert.assertEquals;

import calendar.controller.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
import java.io.File;
import java.io.StringReader;
import org.junit.Before;
import org.junit.Test;
import org.testng.reporters.Files;

/**
 * A Junit test class to test if the exported file contains the right content.
 */
public class ExportIntegrationTest {
  private Model model;
  private View view;

  /**
   * Setus up the model and an appendable view.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    Appendable output = new StringBuilder();
    view = new AppendableView(output);
  }

  @Test
  public void testExportCommand() {
    run("create event A on 2025-10-01\n"
        + "export cal tmp/test.csv\n");

    try {
      String content = Files.readFile(new File("tmp/test.csv"));
      assertEquals(
          "Subject,Description,Start Date,Start Time,End Date,End Time\n"
              + "A,,01/10/2025,08:00 AM,01/10/2025,05:00 PM\n",
          content
      );
    } catch (Exception e) {
      assert false;
    }
  }

  private void run(String commands) {
    Readable input = new StringReader(
        "create calendar --name test --timezone America/New_York" + System.lineSeparator()
            + "use calendar --name test" + System.lineSeparator()
            + commands
            + "exit" + System.lineSeparator()
    );

    new ControllerV1(input).go(model, view);
  }
}
