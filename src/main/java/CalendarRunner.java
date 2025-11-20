import calendar.controller.textual.Controller;
import calendar.controller.textual.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.util.PickReadable;
import calendar.view.gui.v1.View;
import calendar.view.textual.AppendableView;

/**
 * Calendar application entry point.
 */
public class CalendarRunner {
  /**
   * Entry point of the program.
   *
   * @param args command line argument
   */
  public static void main(String[] args) {
//    textual(args);
    gui();
  }

  private static void gui() {
    Model model = new ModelV1();
    calendar.view.gui.View view = new View();
    calendar.controller.gui.Controller controller = new calendar.controller.gui.ControllerV1(model, view);
    controller.go();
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
