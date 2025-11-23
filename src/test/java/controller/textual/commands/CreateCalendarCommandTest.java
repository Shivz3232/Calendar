package controller.textual.commands;

import calendar.controller.textual.Command;
import calendar.controller.textual.commands.CreateCalendarCommand;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.textual.AppendableView;
import calendar.view.textual.View;
import org.junit.Before;
import org.junit.Test;

/**
 * A Junit test class to test the CreateCalendarCommand class.
 */
public class CreateCalendarCommandTest {
  private Command command;
  private Model model;
  private View view;

  /**
   * Sets up a mock model and view.
   */
  @Before
  public void setUp() {
    model = new ModelV1();
    view = new AppendableView(System.out);
  }

  @Test
  public void testInvalidTimezone() {
    command = new CreateCalendarCommand("test", "Asia", "invalid");

    try {
      command.execute(model, view);
      assert false;
    } catch (IllegalArgumentException e) {
      assert true;
    }
  }
}
