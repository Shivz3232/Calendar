import calendar.controller.gui.ControllerEventBus;
import calendar.controller.textual.Controller;
import calendar.controller.textual.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.util.PickReadable;
import calendar.view.gui.v1.View;
import calendar.view.gui.v1.ViewEventBus;
import calendar.view.textual.AppendableView;

/**
 * Calendar application entry point.
 */
public class CalendarRunner {
  /**
   * Entry point of the program.
   *
   * @param args command line argument.
   */
  public static void main(String[] args) {
    if (args.length == 0) {
      gui();
    } else {
      textual(args);
    }
  }

  private static void gui() {
    Model model = new ModelV1();

    ViewEventBus viewEventBus = new ViewEventBus();
    ControllerEventBus controllerEventBus = new ControllerEventBus();

    calendar.controller.gui.ControllerV1 controller =
        new calendar.controller.gui.ControllerV1(controllerEventBus, viewEventBus, model);

    calendar.view.gui.View view = new View(viewEventBus, controllerEventBus);

    view.display();
  }

  private static void textual(String[] args) {
    Readable readable = PickReadable.load(args);

    if (readable == null) {
      return;
    }

    Model model = new ModelV1();
    calendar.view.textual.View view = new AppendableView(System.out);
    Controller controller = new ControllerV1(model, view);
    controller.go(readable);
  }
}
