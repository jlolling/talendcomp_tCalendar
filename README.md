# Talend component tCalendar
Talend input component that generates the rows for a calendar (date dimension) table: one record per day in its output flow, from a start date up to an end date or for a number of years ahead.

Each row carries the date as integer (`yyyyMMdd`, the key) and as date, day of year/month/week, localized week day and month names, week number (ISO 8601 for locales with Monday as first day) with week start and week year, month start and end date, quarter, calendar year, fiscal year, month and quarter (from a configurable fiscal year start), UTC milliseconds and a last-day-of-month flag. The schema is fixed.

Settings: locale for the names, fiscal year start date, start date, and either an end date or the number of years. After the run, `NB_LINE` holds the number of rows produced.

Full documentation: [doc/tCalendar.md](doc/tCalendar.md)

## Compatibility
The component works with Talend Studio and with [Talaxie](https://talaxie.github.io/) ([talaxie.deilink.fr](https://talaxie.deilink.fr)), the open source alternative to Talend Studio.
