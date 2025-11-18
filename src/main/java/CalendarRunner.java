import calendar.controller.TextController;
import calendar.controller.ControllerV1;
import calendar.model.Model;
import calendar.model.ModelV1;
import calendar.util.PickReadable;
import calendar.view.AppendableView;
import calendar.view.View;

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
    Readable readable = PickReadable.load(args);

    if (readable == null) {
      return;
    }

    Model model = new ModelV1();
    View view = new AppendableView(System.out);
    TextController controller = new ControllerV1(model, view);
    controller.go(readable);
  }
}
