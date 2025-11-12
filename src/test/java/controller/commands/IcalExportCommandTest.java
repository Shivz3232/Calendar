package controller.commands;

import static org.junit.Assert.assertEquals;

import calendar.controller.Command;
import calendar.controller.commands.IcalExportCommand;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the IcalExportCommand class.
 */
public class IcalExportCommandTest {
  private MockModel model;
  private View view;
  private Command command;

  private static class MockModel extends ModelV1 {
    public String content;

    @Override
    protected void writeToFile(String filePath, String content) {
      this.content = "hello";
    }
  }

  /**
   * Sets up the mock model and a default view.
   */
  @Before
  public void setUp() {
    model = new MockModel();
    view = new AppendableView(System.out);
  }

  @Test
  public void testHappyPath() {
    try {
      command = new IcalExportCommand("lol");
      assertEquals("hello", model.content);
    } catch (Exception e) {
      assert false;
    }
  }
}
