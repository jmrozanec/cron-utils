package com.cronutils.utils;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DateUtilsTest {

    @Test
    public void workdaysCountPolicyThursday() throws Exception {
        LocalDate date = LocalDate.of(2018, 1, 6);//this is a saturday
        int daysToEndDate = 1;//sunday
        WeekendPolicy policy = WeekendPolicy.THURSDAY_FRIDAY;
        int workdaysCount = DateUtils.workdaysCount(ZonedDateTime.of(date, LocalTime.of(1, 0), ZoneId.of("America/Argentina/Buenos_Aires")), daysToEndDate, new ArrayList<>(), policy);
        assertEquals(2, workdaysCount);
    }

    @Test
    public void workdaysCountPolicyFriday() throws Exception {
        LocalDate date = LocalDate.of(2018, 1, 6);//this is a saturday
        int daysToEndDate = 1;//sunday
        WeekendPolicy policy = WeekendPolicy.FRIDAY_SATURDAY;
        int daysToWorkday = DateUtils.workdaysCount(ZonedDateTime.of(date, LocalTime.of(1, 0), ZoneId.of("America/Argentina/Buenos_Aires")), daysToEndDate, new ArrayList<>(), policy);
        assertEquals(1, daysToWorkday);
    }

    @Test
    public void workdaysCountPolicySaturday() throws Exception {
        LocalDate date = LocalDate.of(2018, 1, 6);//this is a saturday
        int daysToEndDate = 1;//sunday
        WeekendPolicy policy = WeekendPolicy.SATURDAY_SUNDAY;
        int daysToWorkday = DateUtils.workdaysCount(ZonedDateTime.of(date, LocalTime.of(1, 0), ZoneId.of("America/Argentina/Buenos_Aires")), daysToEndDate, new ArrayList<>(), policy);
        assertEquals(0, daysToWorkday);
    }

    @Test
    public void workdaysMay2018Argentina() throws Exception {
        ZonedDateTime start = ZonedDateTime.of(LocalDate.of(2018, 5, 1), LocalTime.of(1, 0), ZoneId.of("America/Argentina/Buenos_Aires"));
        ZonedDateTime end = ZonedDateTime.of(LocalDate.of(2018, 5, 31), LocalTime.of(1, 0), ZoneId.of("America/Argentina/Buenos_Aires"));
        List<ZonedDateTime> holidays = Arrays.asList(
                ZonedDateTime.of(LocalDate.of(2018, 5, 1), LocalTime.of(1, 0), ZoneId.of("America/Argentina/Buenos_Aires")),
                ZonedDateTime.of(LocalDate.of(2018, 5, 25), LocalTime.of(1, 0), ZoneId.of("America/Argentina/Buenos_Aires"))
        );
        WeekendPolicy policy = WeekendPolicy.SATURDAY_SUNDAY;
        int daysToWorkday = DateUtils.workdaysCount(start, end, holidays, policy);
        assertEquals(21, daysToWorkday);
    }

    @Test
    public void countsInclusiveRangesForEveryWeekendPolicy() {
        for (String date : Arrays.asList("2026-10-05T00:00:00Z", "2024-02-26T12:00:00Z",
                "2026-03-02T12:00:00-05:00[America/New_York]", "2026-10-26T12:00:00-04:00[America/New_York]")) {
            ZonedDateTime monday = ZonedDateTime.parse(date);
            checkRanges(monday, WeekendPolicy.THURSDAY_FRIDAY, 4, 5);
            checkRanges(monday, WeekendPolicy.FRIDAY_SATURDAY, 5, 6);
            checkRanges(monday, WeekendPolicy.SATURDAY_SUNDAY, 6, 7);
        }
    }

    private void checkRanges(ZonedDateTime monday, WeekendPolicy policy, int first, int second) {
        for (int day = 0; day < 7; day++) {
            ZonedDateTime start = monday.plusDays(day);
            int expected = 0;
            for (int offset = 0; offset <= 30; offset++) {
                int weekday = start.plusDays(offset).getDayOfWeek().getValue();
                if (weekday != first && weekday != second) {
                    expected++;
                }
                assertEquals(expected, DateUtils.workdaysCount(start, offset, new ArrayList<>(), policy),
                        policy + " starting " + start + " through offset " + offset);
            }
        }
    }

    @Test
    public void weekendDistancesWrapAcrossSunday() {
        ZonedDateTime monday = ZonedDateTime.parse("2026-10-05T00:00:00Z");
        assertEquals(3, WeekendPolicy.daysFromWeekend(WeekendPolicy.THURSDAY_FRIDAY, monday));
        assertEquals(2, WeekendPolicy.daysFromWeekend(WeekendPolicy.FRIDAY_SATURDAY, monday));
        assertEquals(4, WeekendPolicy.daysToWeekend(WeekendPolicy.FRIDAY_SATURDAY, monday));
        assertEquals(0, WeekendPolicy.daysToWeekend(WeekendPolicy.FRIDAY_SATURDAY, monday.plusDays(4)));
    }

    @Test
    public void reversedCalendarRangeHasNoWorkdays() {
        ZonedDateTime start = ZonedDateTime.parse("2026-10-05T00:00:00Z");
        assertEquals(0, DateUtils.workdaysCount(start, -1, new ArrayList<>(), WeekendPolicy.SATURDAY_SUNDAY));
    }
}
