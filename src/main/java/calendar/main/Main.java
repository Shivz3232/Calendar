package calendar.main;

import calendar.controller.Controller;
import calendar.controller.IController;
import calendar.model.IModel;
import calendar.model.Model;
import calendar.util.PickReadable;
import calendar.view.IView;
import calendar.view.View;

public class Main {
  public static void main(String[] args) {
    Readable readable = PickReadable.load(args);

    if (readable == null) {
      return;
    }

    IModel model = new Model();
    IView view = new View(System.out);
    IController controller = new Controller(readable);
    controller.go(model, view);
  }
}
