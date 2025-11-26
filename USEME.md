# How to run

The application can be built using the gradle build command. 

Once built the jar file should be available in `build/libs` directory.

The jar file can be run from the project directory in either modes using the following commands:

## GUI mode

`java -jar build/libs/calendar-1.0.jar`

- Upon start, the application initializes and utilizes a default calendar in the system timezone.
- New calendars can be created by clicking on the "Create Calendar" button in the footer.
- New events can be created by clicking the "Create Calendar" button in the footer.
- The month view initially shows the current month.
- We can navigate between months using the left and right buttons in the header.
- Event details can be viewed by clicking on any event (in a month cell).
- Event details dialog hosts the edit event button.
- Updated event details can be saved by clicking on the save button.
- All dialogs can be closed by clicking the cancel button.
- Error messages for an invalid action will pop up in their own dialog and can be dismissed by clicking on the ok button.

### IMPORTANT NOTE

- We were unable to figure out the right way to refresh the view upon creation of an event.
- Thus, you might see a stale view sometimes.
- In this case, a simple trigger to repaint should fix the view.
- This could be done by: Resizing the window, changing the current month, etc.

## Interactive mode

`java -jar build/libs/calendar-1.0.jar --mode interactive`

## Headless mode

`java -jar build/libs/calendar-1.0.jar --mode headless res/commands.txt`
