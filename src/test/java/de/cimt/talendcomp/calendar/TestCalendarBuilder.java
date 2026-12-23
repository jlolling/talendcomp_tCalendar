package de.cimt.talendcomp.calendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.Test;

public class TestCalendarBuilder {

	private static String format(Date date) {
		return new SimpleDateFormat("yyyy-MM-dd").format(date);
	}

	private static CalendarBuilder build(String locale, String start, String end, String finYearStart) throws Exception {
		CalendarBuilder cb = new CalendarBuilder();
		cb.setLocale(locale);
		cb.setStartDate(start);
		cb.setEndDate(end);
		if (finYearStart != null) {
			cb.setFinancialYearStartDate(finYearStart);
		}
		cb.initializeCalendar();
		return cb;
	}

	/** moves to the given day (yyyyMMdd) */
	private static void moveTo(CalendarBuilder cb, int dateAsInt) {
		while (cb.nextDay()) {
			if (cb.getCurrentDateAsInt() == dateAsInt) {
				return;
			}
		}
		throw new IllegalStateException("Day " + dateAsInt + " not reached");
	}

	@Test
	public void testStartAndEndIncluded() throws Exception {
		CalendarBuilder cb = build("de_DE", "2026-12-28", "2027-01-03", null);
		int count = 0;
		int first = 0;
		int last = 0;
		while (cb.nextDay()) {
			if (count == 0) {
				first = cb.getCurrentDateAsInt();
			}
			last = cb.getCurrentDateAsInt();
			count++;
		}
		assertEquals(20261228, first);
		assertEquals(20270103, last);
		assertEquals(7, count);
	}

	@Test
	public void testWeekStartAndEndMonday() throws Exception {
		CalendarBuilder cb = build("de_DE", "2026-12-28", "2027-01-05", null);
		moveTo(cb, 20261231);
		assertEquals("2026-12-28", format(cb.getCurrentWeekStart()));
		assertEquals("2027-01-03", format(cb.getCurrentWeekEnd()));
		assertEquals(53, cb.getCurrentWeek());
		assertEquals(2026, cb.getCurrentWeekYear());
		moveTo(cb, 20270103);
		assertEquals("2027-01-03", format(cb.getCurrentWeekEnd()));
		assertEquals(7, cb.getCurrentDayOfWeek());
	}

	@Test
	public void testWeekStartAndEndSunday() throws Exception {
		CalendarBuilder cb = build("en_US", "2026-01-25", "2026-02-01", null);
		moveTo(cb, 20260128);
		assertEquals("2026-01-25", format(cb.getCurrentWeekStart()));
		assertEquals("2026-01-31", format(cb.getCurrentWeekEnd()));
	}

	@Test
	public void testLastDayOfMonth() throws Exception {
		CalendarBuilder cb = build("de_DE", "2026-01-01", "2027-01-31", null);
		int countLastDays = 0;
		while (cb.nextDay()) {
			boolean expected = format(cb.getCurrentDate()).equals(format(cb.getCurrentMonthEnd()));
			assertEquals("Day " + cb.getCurrentDateAsInt(), expected, cb.isLastDayOfMonth());
			if (cb.isLastDayOfMonth()) {
				countLastDays++;
			}
		}
		assertEquals(13, countLastDays);
	}

	@Test
	public void testLastDayOfMonthDecember() throws Exception {
		CalendarBuilder cb = build("de_DE", "2026-12-30", "2027-01-01", null);
		moveTo(cb, 20261230);
		assertFalse(cb.isLastDayOfMonth());
		moveTo(cb, 20261231);
		assertTrue(cb.isLastDayOfMonth());
		moveTo(cb, 20270101);
		assertFalse(cb.isLastDayOfMonth());
	}

	private static void assertFinancial(String finYearStart, int dateAsInt, int finYear, int finMonth, int finQuarter) throws Exception {
		CalendarBuilder cb = build("de_DE", "2026-01-01", "2027-12-31", finYearStart);
		moveTo(cb, dateAsInt);
		assertEquals(finYearStart + " " + dateAsInt + " year", finYear, cb.getFinancialYear());
		assertEquals(finYearStart + " " + dateAsInt + " month", finMonth, cb.getFinancialMonth());
		assertEquals(finYearStart + " " + dateAsInt + " quarter", finQuarter, cb.getFinancialQuarter());
	}

	@Test
	public void testFinancialYearFullDate() throws Exception {
		assertFinancial("2000-04-01", 20260331, 2025, 12, 4);
		assertFinancial("2000-04-01", 20260401, 2026, 1, 1);
		assertFinancial("2000-04-01", 20270101, 2026, 10, 4);
	}

	@Test
	public void testFinancialYearMonthDay() throws Exception {
		assertFinancial("03-01", 20260228, 2025, 12, 4);
		assertFinancial("03-01", 20260301, 2026, 1, 1);
		assertFinancial("04-01", 20260401, 2026, 1, 1);
		assertFinancial("10-01", 20261231, 2026, 3, 1);
	}

	@Test
	public void testFinancialYearDayMonth() throws Exception {
		assertFinancial("01.04.", 20260331, 2025, 12, 4);
		assertFinancial("1.4", 20260401, 2026, 1, 1);
	}

	@Test(expected = IllegalArgumentException.class)
	public void testFinancialYearInvalid() throws Exception {
		new CalendarBuilder().setFinancialYearStartDate("13-01");
	}

}
