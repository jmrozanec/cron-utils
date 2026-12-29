package com.cronutils.builder;

import org.junit.jupiter.api.Test;

import com.cronutils.model.Cron;
import com.cronutils.model.CronType;
import com.cronutils.model.definition.CronDefinition;
import com.cronutils.model.definition.CronDefinitionBuilder;
import com.cronutils.model.definition.TestCronDefinitionsFactory;

import static com.cronutils.model.field.expression.FieldExpressionFactory.*;
import static org.junit.jupiter.api.Assertions.*;

public class CronBuilderQuartzIntegrationTest {

    private CronBuilder cronWithDayOfYear() {
        return CronBuilder.cron(TestCronDefinitionsFactory.withDayOfYearDefinitionWhereYearAndDoYOptionals())
                .withSecond(on(0))
                .withMinute(on(0))
                .withHour(on(0))
                .withMonth(on(1))
                .withYear(always())
                .withDoY(on(5));
    }

    @Test
    void shouldRejectDayOfYearWhenBothOtherDayFieldsAreMissing() {
        assertThrows(IllegalArgumentException.class, cronWithDayOfYear()::instance);
    }

    @Test
    void shouldRejectDayOfYearWithoutDayOfWeek() {
        assertThrows(IllegalArgumentException.class, cronWithDayOfYear().withDoM(questionMark())::instance);
    }

    @Test
    void shouldRejectDayOfYearWithoutDayOfMonth() {
        assertThrows(IllegalArgumentException.class, cronWithDayOfYear().withDoW(questionMark())::instance);
    }

    @Test
    void shouldAllowDayOfYearWhenBothOtherDayFieldsAreQuestionMarks() {
        Cron cron = cronWithDayOfYear().withDoM(questionMark()).withDoW(questionMark()).instance();
        assertEquals("0 0 0 ? 1 ? * 5", cron.asString());
    }

    @Test
    void shouldAllowBothDoWAndDoMWhenAlways() {
        CronDefinition quartzDefinition = CronDefinitionBuilder.instanceDefinitionFor(CronType.QUARTZ);
        CronBuilder cronBuilder = CronBuilder.cron(quartzDefinition)
                .withSecond(on(0))
                .withMinute(on(1))
                .withHour(on(13))
                .withDoM(always())
                .withMonth(always())
                .withDoW(questionMark())
                .withYear(always());
        Cron cron = cronBuilder.instance();

        assertDoesNotThrow(() -> {
            // This should not throw a validation error
            cron.validate();
        });

        assertEquals("0 1 13 * * ? *", cron.asString());
    }

    @Test
    void shouldAllowDoMWithQuestionMarkDoW() {
        CronDefinition quartzDefinition = CronDefinitionBuilder.instanceDefinitionFor(CronType.QUARTZ);
        CronBuilder cronBuilder = CronBuilder.cron(quartzDefinition)
                .withSecond(on(0))
                .withMinute(on(1))
                .withHour(on(13))
                .withDoM(on(1))
                .withMonth(always())
                .withDoW(questionMark())
                .withYear(always());
        Cron cron = cronBuilder.instance();

        assertDoesNotThrow(() -> {
            // This should not throw a validation error
            cron.validate();
        });

        assertEquals("0 1 13 1 * ? *", cron.asString());
    }

    @Test
    void shouldAllowDoWWithQuestionMarkDoM() {
        CronDefinition quartzDefinition = CronDefinitionBuilder.instanceDefinitionFor(CronType.QUARTZ);
        CronBuilder cronBuilder = CronBuilder.cron(quartzDefinition)
                .withSecond(on(0))
                .withMinute(on(1))
                .withHour(on(13))
                .withDoM(questionMark())
                .withMonth(always())
                .withDoW(on(1))
                .withYear(always());
        Cron cron = cronBuilder.instance();

        assertDoesNotThrow(() -> {
            // This should not throw a validation error
            cron.validate();
        });

        assertEquals("0 1 13 ? * 1 *", cron.asString());
    }
}
