package calendar.controller;

import calendar.model.IModel;
import calendar.view.IView;

public interface ICommand {
  void execute(IModel model, IView view);
}
