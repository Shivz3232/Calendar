package calendar.controller.commands;

import calendar.controller.ICommand;
import calendar.model.IEvent;
import calendar.model.IModel;
import calendar.controller.commands.EditScope;
import calendar.controller.commands.EditProperty;
import calendar.view.IView;
import java.time.LocalDateTime;

public class EditCommand implements ICommand {
  private final EditScope scope;
  private final EditProperty property;
  private final IEvent targetEvent;
  private final String newValue;

  public EditCommand(EditScope scope, EditProperty property, IEvent targetEvent, String newValue) {
    this.scope = scope;
    this.property = property;
    this.targetEvent = targetEvent;
    this.newValue = newValue;
  }

  @Override
  public void execute(IModel model, IView view) {
    switch (scope) {
      case SINGLE:
        model.editEvent(property, targetEvent, newValue);
        break;
      case FORWARD:
        model.editEventsForward(property, targetEvent, newValue);
        break;
      case SERIES:
        model.editEventSeries(property, targetEvent, newValue);
        break;
    }
  }
}