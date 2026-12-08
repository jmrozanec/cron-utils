/*
 * Copyright 2015 jmrozanec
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

package com.cronutils.mapper;

import com.cronutils.model.Cron;
import com.cronutils.model.CronType;
import com.cronutils.model.definition.CronDefinitionBuilder;
import com.cronutils.model.time.ExecutionTime;
import com.cronutils.parser.CronParser;
import org.junit.jupiter.api.Test;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CronMapperIntegrationTest {

    @Test
    public void testSpecificTimeCron4jToQuartz() {
        assertEquals("0 30 8 10 6 ? *", CronMapper.fromCron4jToQuartz().map(cron4jParser().parse("30 8 10 6 *")).asString());
    }

    @Test
    public void testMoreThanOneInstanceCron4jToQuartz() {
        assertEquals("0 0 11,16 * * ? *", CronMapper.fromCron4jToQuartz().map(cron4jParser().parse("0 11,16 * * *")).asString());
    }

    @Test
    public void testRangeOfTimeCron4jToQuartz() {
        final String expression = "0 9-18 * * 1-3";
        final String expected = "0 0 9-18 ? * 2-4 *";
        assertEquals(expected, CronMapper.fromCron4jToQuartz().map(cron4jParser().parse(expression)).asString());
    }

    @Test
    public void testSpecificTimeQuartzToCron4j() {
        final String expression = "5 30 8 10 6 ? 1984";
        assertEquals("30 8 10 6 *", CronMapper.fromQuartzToCron4j().map(quartzParser().parse(expression)).asString());
    }

    @Test
    public void testMoreThanOneInstanceQuartzToCron4j() {
        final String expression = "5 0 11,16 * * ? 1984";
        assertEquals("0 11,16 * * *", CronMapper.fromQuartzToCron4j().map(quartzParser().parse(expression)).asString());
    }

    @Test
    public void testRangeOfTimeQuartzToCron4j() {
        final String expected = "0 9-18 * * 0-2";
        final String expression = "5 0 9-18 ? * 1-3 1984";
        assertEquals(expected, CronMapper.fromQuartzToCron4j().map(quartzParser().parse(expression)).asString());
    }

    @Test
    public void testRangeOfTimeQuartzToSpring() {
        final String expected = "5 0 9-18 ? * 0-2";
        final String expression = "5 0 9-18 ? * 1-3 1984";
        assertEquals(expected, CronMapper.fromQuartzToSpring().map(quartzParser().parse(expression)).asString());
    }

    @Test
    public void testDaysOfWeekUnixToQuartz() {
        final String input = "* * * * 3,5-6,*/2,2/3,7/4";
        final String expected = "0 * * ? * 4,6-7,*/2,3/3,1/4 *";
        assertEquals(expected, CronMapper.fromUnixToQuartz().map(unixParser().parse(input)).asString());
    }

    /**
     * Issue #36, #56: Unix to Quartz not accurately mapping every minute pattern
     * or patterns that involve every day of month and every day of week.
     */
    @Test
    public void testEveryMinuteUnixToQuartz() {
        final String input = "* * * * *";
        final String expected1 = "0 * * * * ? *";
        final String expected2 = "0 * * ? * * *";
        final String mapping = CronMapper.fromUnixToQuartz().map(unixParser().parse(input)).asString();
        assertTrue(
                Arrays.asList(expected1, expected2).contains(mapping),
                String.format("Expected [%s] or [%s] but got [%s]", expected1, expected2, mapping)
        );
    }

    /**
     * Issue #36, #56: Unix to Quartz not accurately mapping every minute pattern
     * or patterns that involve every day of month and every day of week.
     */
    @Test
    public void testUnixToQuartzQuestionMarkRequired() {
        final String input = "0 0 * * 1";
        final String expected = "0 0 0 ? * 2 *";
        final String mapping = CronMapper.fromUnixToQuartz().map(unixParser().parse(input)).asString();
        assertEquals(expected, mapping, String.format("Expected [%s] but got [%s]", expected, mapping));
    }

    @Test
    public void testSpecificTimeSpring53ToQuartz() {
        final String expression = "15 30 8 10 6 ?";
        assertEquals("15 30 8 10 6 ? *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse(expression)).asString());
    }

    @Test
    public void testEveryDaySpring53ToQuartz() {
        final String expression = "*/10 0 12 * * *";
        assertEquals("*/10 0 12 * * ? *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse(expression)).asString());
    }

    @Test
    public void testRangeOfDaysOfWeekSpring53ToQuartz() {
        assertEquals("0 0 9 ? * 2-6 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 9 * * 1-5")).asString());
        assertEquals("0 0 9 ? * 2-6 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 9 ? * MON-FRI")).asString());
    }

    @Test
    public void testSundaySpring53ToQuartz() {
        assertEquals("0 0 9 ? * 1 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 9 ? * 0")).asString());
        assertEquals("0 0 9 ? * 1 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 9 ? * 7")).asString());
        assertEquals("0 0 9 ? * 1 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 9 ? * SUN")).asString());
        assertEquals("0 0 9 ? * 7,1 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 9 ? * 6,0")).asString());
    }

    @Test
    public void testLastDayOfWeekInMonthSpring53ToQuartz() {
        assertEquals("0 0 0 ? * 6L *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 0 ? * 5L")).asString());
        assertEquals("0 0 0 ? * 6L *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 0 ? * FRIL")).asString());
    }

    @Test
    public void testNthDayOfWeekInMonthSpring53ToQuartz() {
        assertEquals("0 15 10 ? * 6#3 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 15 10 ? * 5#3")).asString());
        assertEquals("0 15 10 ? * 2#1 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 15 10 ? * MON#1")).asString());
    }

    @Test
    public void testLastDayOfMonthSpring53ToQuartz() {
        assertEquals("0 0 0 L * ? *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 0 L * *")).asString());
        assertEquals("0 0 0 L-3 * ? *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 0 L-3 * ?")).asString());
    }

    @Test
    public void testNearestWeekdaySpring53ToQuartz() {
        assertEquals("0 0 0 15W * ? *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 0 15W * ?")).asString());
        assertEquals("0 0 0 LW * ? *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("0 0 0 LW * *")).asString());
    }

    @Test
    public void testNicknameSpring53ToQuartz() {
        assertEquals("0 0 0 * * ? *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("@daily")).asString());
        assertEquals("0 0 0 ? * 1 *", CronMapper.fromSpring53ToQuartz().map(spring53Parser().parse("@weekly")).asString());
    }

    /**
     * Quartz does not support a day of month and a day of week in the same expression.
     */
    @Test
    public void testDayOfMonthAndDayOfWeekSpring53ToQuartz() {
        final Cron cron = spring53Parser().parse("0 0 0 1 * MON");
        assertThrows(IllegalArgumentException.class, () -> CronMapper.fromSpring53ToQuartz().map(cron));
    }

    @Test
    public void testSameExecutionTimesSpring53ToQuartz() {
        final ZonedDateTime start = ZonedDateTime.of(2025, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        for (final String expression : Arrays.asList("*/10 0 12 * * *", "0 0 9 * * 1-5", "0 0 9 ? * 6,0", "0 0 0 ? * 5L",
                "0 15 10 ? * 5#3", "0 0 0 L * *", "0 0 0 L-3 * ?", "0 0 0 15W * ?", "0 0 0 LW * *")) {
            final Cron spring53 = spring53Parser().parse(expression);
            final Cron quartz = CronMapper.fromSpring53ToQuartz().map(spring53);
            final ExecutionTime spring53Time = ExecutionTime.forCron(spring53);
            final ExecutionTime quartzTime = ExecutionTime.forCron(quartz);
            ZonedDateTime spring53Next = start;
            ZonedDateTime quartzNext = start;
            for (int i = 0; i < 12; i++) {
                spring53Next = spring53Time.nextExecution(spring53Next).orElseThrow();
                quartzNext = quartzTime.nextExecution(quartzNext).orElseThrow();
                assertEquals(spring53Next, quartzNext, String.format("%s mapped to %s", expression, quartz.asString()));
            }
        }
    }

    private CronParser cron4jParser() {
        return new CronParser(CronDefinitionBuilder.instanceDefinitionFor(CronType.CRON4J));
    }

    private CronParser quartzParser() {
        return new CronParser(CronDefinitionBuilder.instanceDefinitionFor(CronType.QUARTZ));
    }

    private CronParser unixParser() {
        return new CronParser(CronDefinitionBuilder.instanceDefinitionFor(CronType.UNIX));
    }

    private CronParser spring53Parser() {
        return new CronParser(CronDefinitionBuilder.instanceDefinitionFor(CronType.SPRING53));
    }
}
