## Which features work and which don't

- All expected features from Assignment 6 spec are working.
- We were only able to implement Month view in this submission.

## Replaced repository class variable with calendars

Earlier the model class was directly speaking with the repository. Going multi timezone with this setup
proved to be cumbersome due to having to store the calendar and timezone info into each event. Thus, by using the
Adapter design pattern we created a new wrapper class on top of repository, that keeps track of which timezone 
the events in a repository belong to.

Finally, to bring this all together we decoupled managing multiple calendars from the model
by moving it to a separate class named Calendars. Calendars is responsible for creating, managing and retrieving multiple
"Calendar"s.

This gave us the flexibility of assigning name and timezone to a repository, enabling us to extend the
model to support the new multi-calendar features.


## Moved export logic to model.

Having the export functionality in the controller exposes the Event interface, making the controller tightly
coupled with the ModelV1. Thus moving the export functions to the model decouples the two.

## Moved printing logic to model

Having the print functionality in the controller exposes the Event interface, making the controller tightly
coupled with the ModelV1. Thus moving the print function to the model decouples the two.

## Had to split create command parser

Create command parser now had to be split to handle the two cases of creating events and calendars.
We again do this by following ControllerV1, i.e., by using a hashmap for extensibility.

## Had to split edit command parser

Edit command parser now had to be split to handle the two cases of editing events and calendars.
We again do this by following ControllerV1, i.e., by using a hashmap for extensibility.

## Shifted from LocalDateTime to ZonedDateTime

Since we are now concerned with maintaining the timezone, using ZonedDateTime proved be a beneficial move,
allowing us to easily work with and manipulate timezones.

## Storing weekdays in event to simplify copying event series.

Since we are required to maintain integrity of an event series during copying, persisting the series metadata such
as weekdays helped us avoid reverse engineering the set of events to determine the series parameters.
