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

import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

public class DateUtils {
    private DateUtils(){}

    public static int workdaysCount(ZonedDateTime startDate, int days, List<ZonedDateTime> holidays, WeekendPolicy weekendPolicy){
        return workdaysCount(startDate, startDate.plusDays(days), holidays, weekendPolicy);
    }

    public static int workdaysCount(ZonedDateTime startDate, ZonedDateTime endDate, List<ZonedDateTime> holidays, WeekendPolicy weekendPolicy){
        LocalDate start = startDate.toLocalDate();
        LocalDate end = endDate.withZoneSameInstant(startDate.getZone()).toLocalDate();
        if (end.isBefore(start)) {
            return 0;
        }

        // Count calendar dates, not elapsed 24-hour periods across DST changes.
        long days = ChronoUnit.DAYS.between(start, end) + 1;
        long workdays = days / 7 * 5;
        for (int i = 0; i < days % 7; i++) {
            if (weekendPolicy.isWorkday(start.getDayOfWeek().plus(i))) {
                workdays++;
            }
        }

        Collections.sort(holidays);
        holidays = holidaysInRange(startDate, endDate, holidays);
        return Math.toIntExact(workdays - holidays.size());
    }

    private static List<ZonedDateTime> holidaysInRange(ZonedDateTime startDate, ZonedDateTime endDate, List<ZonedDateTime> holidays){
        if(holidays.isEmpty()){
            return holidays;
        }
        int idxstart = findIdx(0, holidays.size()-1, startDate, holidays);
        int idxend = findIdx(0, holidays.size()-1, endDate, holidays);
        return holidays.subList(idxstart, idxend+1);
    }

    private static int findIdx(int startidx, int endidx, ZonedDateTime endDate, List<ZonedDateTime> holidays){
        if(startidx==endidx){
            return startidx;
        }
        int pivot = (endidx-startidx)/2;

        if(holidays.get(pivot).equals(endDate)){
            return pivot;
        }
        if(holidays.get(pivot).isBefore(endDate)){
            return findIdx(++pivot, endidx, endDate, holidays);
        }else{
            return findIdx(startidx, pivot, endDate, holidays);
        }
    }
}
