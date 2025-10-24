package calendar.controller;

import calendar.model.IModel;
import java.io.IOException;

public interface ICommand {
  void execute(IModel model);
}
