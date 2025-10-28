package calendar.main;

import calendar.controller.Controller;
import calendar.controller.IController;
import calendar.model.IModel;
import calendar.model.Model;
import calendar.view.IView;
import calendar.view.View;
import java.io.InputStreamReader;

public class Main {
  public static void main(String[] args) {
    IModel model = new Model();
    IView view = new View(System.out);
    IController controller = new Controller(new InputStreamReader(System.in));

    controller.go(model, view);
  }
}
