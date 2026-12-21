/*
 * Copyright 2014 jmrozanec
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.cronutils.utils;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;

public enum WeekendPolicy {
    THURSDAY_FRIDAY(DayOfWeek.THURSDAY),
    FRIDAY_SATURDAY(DayOfWeek.FRIDAY),
    SATURDAY_SUNDAY(DayOfWeek.SATURDAY);

    private final DayOfWeek firstWeekendDay;

    WeekendPolicy(DayOfWeek firstWeekendDay) {
        this.firstWeekendDay = firstWeekendDay;
    }

    // Rotate the week so the five workdays have offsets 0..4 and the weekend 5..6.
    private int weekOffset(DayOfWeek day) {
        return Math.floorMod(day.getValue() - firstWeekendDay.plus(2).getValue(), 7);
    }

    boolean isWorkday(DayOfWeek day) {
        return weekOffset(day) < 5;
    }

    public static int daysToWeekend(WeekendPolicy policy, ZonedDateTime date) {
        return Math.max(0, 5 - policy.weekOffset(date.getDayOfWeek()));
    }

    public static int daysFromWeekend(WeekendPolicy policy, ZonedDateTime date) {
        int offset = policy.weekOffset(date.getDayOfWeek());
        return offset < 5 ? offset + 1 : 0;
    }
}
