package calendar.controller;

import calendar.model.IModel;
import java.io.IOException;

public interface IController {
  void go(IModel model) throws IOException;
}
