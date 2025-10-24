# Event details:
## Event fields
- Subject - required
- Start timestamp - required
- End timestamp - optional - default: All day event.
- Description - optional
- Location - physical/online - optional - default: online
- visibility - public/private - optional - default: private
- Keys: `subject`, `start`, `end`, `description`, `location`, `status`
- Types: `string`, `dateStringTtimeString`, `dateStringTtimeString`, `string`, `string` and `string`

## Misc
- Event primary key: (subject, start timestamp, end timestamp)
- All day event: 8am - 5pm
- Event can span several days
- End timestamp cannot be lower than start timestamp

## Recurring events
- A recurring event cannot span more than one day: Be careful if a recurring event clashes with another event.