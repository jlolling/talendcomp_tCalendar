# tCalendar

Talend input component that generates the rows of a calendar table (a date dimension for a data warehouse): one record per day in its output flow, with week, month, quarter and fiscal year attributes and localized names.

> **Applies to:** component version 1.6 (`pom.xml`), code state December 2026.

## Contents

1. [How it works](#how-it-works)
2. [Installation](#installation)
3. [Quick start](#quick-start)
4. [Basic settings](#basic-settings)
5. [Output schema](#output-schema)
6. [Weeks and locale](#weeks-and-locale)
7. [Fiscal year](#fiscal-year)
8. [Return values](#return-values)
9. [Error handling](#error-handling)
10. [Known limitations](#known-limitations)
11. [Changes](#changes)

## How it works

tCalendar is a start component (palette family `Business_Intelligence`). It has no input flow and exactly one output flow (`Main`). When the subjob runs, it:

1. Sets up a calendar for the configured locale, beginning at the start date at 00:00:00.000 in the JVM's default time zone.
2. Sends one row per day to the output flow (without an output connection it only counts the days), starting with the start date and ending with the end date (both included).
3. Puts the number of rows into `NB_LINE` once the last row has been sent.

The output schema is fixed: all columns are predefined and read-only. A typical job sends the rows through a `tMap` (for example to join holidays or business days from lookups) into the calendar table of the warehouse.

![Typical job: tCalendar, tMap with lookups, database output](tCalendar_scenario1.png)

## Installation

Build the component with `mvn clean install` in the project folder. The build copies the finished component into the Studio user component folder (`${custom_component_folder}` from `~/.m2/settings.xml`). The component works with Talend Studio and with [Talaxie](https://talaxie.github.io/).

## Quick start

1. Drag `tCalendar` from the palette family *Business_Intelligence* into the job.
2. Connect its `Main` output to the next component, for example a `tLogRow` or a database output.
3. Set **Start date**, for example `"2020-01-01"`.
4. Either leave **Set end date** unchecked and set **Number of years** (default `2`), or check it and enter an **End date**, for example `"2030-12-31"`.
5. Optionally set **Locale** (for example `"de_DE"`) and **Financial year start date** (for example `"04-01"`).

![Settings and the fixed schema](tCalendar_screenshot_12.png)

## Basic settings

All text fields take Java expressions, so string values need quotes and context variables can be used.

| Parameter | Type | Description |
|---|---|---|
| **Schema** | schema | Fixed output schema, see [Output schema](#output-schema). |
| **Locale** | String expression | Locale for the day and month names and for the first day of the week, written as `language` or `language_COUNTRY`, e.g. `"de"`, `"de_DE"`, `"en_GB"`. Empty: the JVM's default locale. See [Weeks and locale](#weeks-and-locale). |
| **Financial year start date** | String expression | First day of the fiscal year. Only month and day are used. Accepted: month and day as `"MM-dd"` (e.g. `"04-01"` for 1 April) or `"dd.MM."` (e.g. `"01.04."`), or a complete date in any of the formats of **Start date** (e.g. `"2000-04-01"`), whose year is ignored. Empty: no fiscal year, see [Fiscal year](#fiscal-year). |
| **Start date** | String or `java.util.Date` expression | First day of the calendar. Required. A string is parsed with a list of common formats, for example `yyyy-MM-dd`, `dd.MM.yyyy`, `MM/dd/yyyy`, `yyyyMMdd`. A time part is dropped. |
| **Set end date** | check box | Unchecked (default): the calendar ends after **Number of years**. Checked: it ends at **End date**. |
| **End date** | String or `java.util.Date` expression | Last day of the calendar (included). Shown only when **Set end date** is checked. |
| **Number of years** | int expression | Default `2`. Shown only when **Set end date** is unchecked. The end is counted **from today**, not from the start date: the last row is today's date plus this many years. A start date in the past therefore gives more years than this number. |

The advanced settings only show the release label.

## Output schema

| Column | Type | Description |
|---|---|---|
| `DATE_AS_INT` | int (key) | Date as integer `yyyyMMdd`, e.g. `20261223`. |
| `DATE_AS_DATE` | Date | The day at 00:00:00. |
| `DAY_OF_YEAR_AS_INT` | int | Day of the year, starting with 1. |
| `DAY_OF_WEEK_AS_INT` | int | Day of the week, starting with 1. Monday = 1 … Sunday = 7 for locales whose week starts on Monday, Sunday = 1 … Saturday = 7 otherwise. |
| `WEEK_DAY_NAME` | String | Localized day name, e.g. `Montag`, `Monday`. |
| `WEEK_DAY_SHORT_NAME` | String | Localized short day name, e.g. `Mo.`, `Mon`. |
| `WEEK_AS_INT` | int | Week of the year. ISO 8601 week number for locales whose week starts on Monday, see [Weeks and locale](#weeks-and-locale). |
| `WEEK_START_DATE` | Date | First day of the week of this day. |
| `WEEK_END_DATE` | Date | Last day of the week of this day (week start + 6 days). |
| `YEAR_OF_WEEK_AS_INT` | int | Year the week belongs to, e.g. 2026 for 2027-01-01 (week 53 of 2026). |
| `DAY_OF_MONTH_AS_INT` | int | Day of the month, starting with 1. |
| `MONTH_AS_INT` | int | Month, 1 = January. |
| `MONTH_NAME` | String | Localized month name. |
| `MONTH_SHORT_NAME` | String | Localized short month name. |
| `MONTH_START_DATE` | Date | First day of the month. |
| `MONTH_END_DATE` | Date | Last day of the month. |
| `QUARTER_AS_INT` | int | Calendar quarter, 1 to 4. |
| `CAL_YEAR_AS_INT` | int | Calendar year. |
| `FIN_YEAR_AS_INT` | int | Fiscal year, see [Fiscal year](#fiscal-year). |
| `FIN_MONTH_AS_INT` | int | Month within the fiscal year, starting with 1. |
| `FIN_QUARTER_AS_INT` | int | Quarter within the fiscal year, 1 to 4. |
| `UTC_MILLISECONDS` | long | Milliseconds since 1970-01-01 UTC of the start of the day (midnight in the JVM's default time zone). |
| `IS_LAST_DAY_OF_MONTH` | boolean | `true` on the last day of a month. |

## Weeks and locale

The locale decides the day and month names and the first day of the week. Weeks always need at least 4 days in the new year to count as week 1.

- Locales with Monday as first day (e.g. `de_DE`, `en_GB`, `fr_FR`) give ISO 8601 weeks: Monday to Sunday, week 1 is the week with the first Thursday. Example with `de_DE`: 2026-12-28 to 2027-01-03 is week 53 of 2026.
- Locales with Sunday as first day (e.g. `en_US`) give weeks from Sunday to Saturday. These are not ISO weeks, even though the schema comment says so.
- A locale with language only (`"de"`, `"en"`, `"es"`) has no country, so Java falls back to Sunday as first day for most languages. Give the country (`"de_DE"`) when you need ISO weeks.

## Fiscal year

With **Financial year start date** set (e.g. 1 April):

- `FIN_YEAR_AS_INT` is the calendar year in which the fiscal year started: 2027-01-01 belongs to fiscal year 2026, 2027-04-01 to 2027.
- `FIN_MONTH_AS_INT` counts from the start month: April = 1 … March = 12. Only the month of the start date counts here, the day is ignored.
- `FIN_QUARTER_AS_INT` is derived from the fiscal month: April–June = 1 and so on.

Without a fiscal year start, `FIN_MONTH_AS_INT` and `FIN_QUARTER_AS_INT` equal the calendar month and quarter, and `FIN_YEAR_AS_INT` equals `YEAR_OF_WEEK_AS_INT` (the year of the week, not the calendar year: 2027-01-01 gives 2026).

## Return values

| Variable | Availability | Description |
|---|---|---|
| `NB_LINE` | after | Number of rows sent, read with `((Integer) globalMap.get("tCalendar_1_NB_LINE"))`. |
| `ERROR_MESSAGE` | on error | Message of the error that occurred while setting up the calendar (e.g. a date that cannot be parsed). |

## Error handling

An invalid start, end or fiscal year start date or locale setting stops the job with the exception. The message is also stored in `ERROR_MESSAGE`. There is no "die on error" option.

## Known limitations

- **Number of years counts from today**, not from the start date, so the content of the table changes with the day the job runs. Use **Set end date** for a reproducible range.
- **Week numbers depend on the locale**, see [Weeks and locale](#weeks-and-locale): give a locale with country and Monday as first day (e.g. `"de_DE"`) for ISO weeks.
- **Time zone:** days are calculated in the JVM's default time zone. Set `-Duser.timezone` for the job if the server's time zone differs from the one the calendar is meant for.

## Changes

| Version | Changes |
|---|---|
| 1.6 | Palette name (`LONG_NAME`) is *Calendar Table Generator* (German: *Kalendertabellen-Generator*, French: *Générateur de table calendrier*), was *Calendar Utility*. |
| 1.5 | `WEEK_END_DATE` is the last day of the week (was the first day of the next week). `IS_LAST_DAY_OF_MONTH` is `true` on December 31st (was `false`). The fiscal year start accepts `"MM-dd"` and `"dd.MM."` (`"03-01"` was read as December 1st). The job compiles without an output connection. Java 17. |
