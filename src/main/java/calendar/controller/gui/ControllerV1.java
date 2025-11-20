package calendar.controller.gui;

import calendar.model.Model;
import calendar.view.gui.View;
import java.util.Objects;
import java.util.TimeZone;

public class ControllerV1 implements Controller {
  private final Model model;
  private final View view;

  public ControllerV1(Model model, View view) {
    this.model = Objects.requireNonNull(model);
    this.view = Objects.requireNonNull(view);
  }

  @Override
  public void go() {
    model.createCalendar("default", TimeZone.getDefault());
    model.useCalendar("default");

    view.display();
  }
}
