package controller.commands;

import calendar.controller.Command;
import calendar.controller.commands.CreateCalendarCommand;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.view.AppendableView;
import calendar.view.View;
import org.junit.Before;
import org.junit.Test;

public class CreateCalendarCommandTest {
  private Command command;
  private Model model;
  private View view;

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
