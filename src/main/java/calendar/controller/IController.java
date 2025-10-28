package calendar.controller;

import calendar.model.IModel;
import calendar.view.IView;

public interface IController {
  void go(IModel model, IView view);
}
