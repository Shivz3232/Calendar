- Mock view events while testing

## View
- ViewImpl extends JFrame implements IView, ActionListener
- Contains event handlers array
- View#addEventListener(IViewListener controller)

## IView
- addEventListener(IViewListener)
- renderEvent(IViewEvent event);

## Controller
- Controller immpements IController, IViewListener
- adds itself as the listener to view during construction
- Controller#handleLoadEvents()
- Controller#requestEvents(String start, String end)
- view.renderEvent is being called inside handleLoadEvents.

## IViewListener
- handleLoadEvents()