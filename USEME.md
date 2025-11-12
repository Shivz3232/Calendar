# How to run

The application can be built using the gradle build command. 

Once built the jar file should be available in `build/libs` directory.

The jar file can be run from the project directory in either modes using the following commands:

## Interactive mode

`java -jar build/libs/calendar-1.0.jar --mode interactive`

## Headless mode

`java -jar build/libs/calendar-1.0.jar --mode headless res/commands.txt`
