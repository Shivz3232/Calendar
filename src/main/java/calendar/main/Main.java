package calendar.main;

import calendar.controller.Controller;
import calendar.controller.IController;
import calendar.model.IModel;
import calendar.model.Model;
import java.io.IOException;
import java.io.InputStreamReader;

public class Main {
  public static void main(String[] args) {
    IController controller = new Controller(new InputStreamReader(System.in), System.out);
    IModel model = new Model();

    try {
      controller.go(model);
    } catch (IOException e) {
      System.out.println("Error: " + e.getMessage());
    }
  }
}
