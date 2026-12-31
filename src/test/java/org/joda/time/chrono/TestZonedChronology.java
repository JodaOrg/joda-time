/*
 *  Copyright 2001-2014 Stephen Colebourne
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.joda.time.chrono;

import junit.framework.TestCase;
import junit.framework.TestSuite;

import org.joda.time.Chronology;
import org.joda.time.DateTime;
import org.joda.time.DateTimeField;
import org.joda.time.DateTimeZone;
import org.joda.time.DurationField;

/**
 * Tests the time zone offset arithmetic performed by ZonedChronology.
 */
public class TestZonedChronology extends TestCase {

    private static final DateTimeZone PLUS_NINE = DateTimeZone.forOffsetHours(9);
    private static final DateTimeZone MINUS_FIVE = DateTimeZone.forOffsetHours(-5);

    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }

    public static TestSuite suite() {
        return new TestSuite(TestZonedChronology.class);
    }

    public TestZonedChronology(String name) {
        super(name);
    }

    //-----------------------------------------------------------------------
    public void testDurationFieldAddOverflow() {
        DurationField field = ISOChronology.getInstance(PLUS_NINE).hours();
        try {
            field.add(Long.MIN_VALUE, -9);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
        field = ISOChronology.getInstance(MINUS_FIVE).hours();
        try {
            field.add(Long.MAX_VALUE, 5);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    public void testDurationFieldGetDifferenceOverflow() {
        DurationField field = ISOChronology.getInstance(PLUS_NINE).hours();
        try {
            field.getDifferenceAsLong(Long.MAX_VALUE, Long.MIN_VALUE);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    //-----------------------------------------------------------------------
    public void testDateTimeFieldAddOverflow() {
        DateTimeField field = ISOChronology.getInstance(PLUS_NINE).hourOfDay();
        try {
            field.add(Long.MIN_VALUE, -9);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
        try {
            field.addWrapField(Long.MIN_VALUE, -1);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
        field = ISOChronology.getInstance(MINUS_FIVE).hourOfDay();
        try {
            field.add(Long.MAX_VALUE, 5);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    public void testDateTimeFieldRoundOverflow() {
        try {
            ISOChronology.getInstance(PLUS_NINE).hourOfDay().roundFloor(Long.MIN_VALUE);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
        try {
            ISOChronology.getInstance(MINUS_FIVE).hourOfDay().roundCeiling(Long.MAX_VALUE);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    public void testDateTimeFieldGetDifferenceOverflow() {
        DateTimeField field = ISOChronology.getInstance(PLUS_NINE).hourOfDay();
        try {
            field.getDifferenceAsLong(Long.MAX_VALUE, Long.MIN_VALUE);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    //-----------------------------------------------------------------------
    public void testConvertLocalToUTCOverflowWithOriginal() {
        try {
            PLUS_NINE.convertLocalToUTC(Long.MIN_VALUE, false, 0L);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
        try {
            MINUS_FIVE.convertLocalToUTC(Long.MAX_VALUE, false, 0L);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    //-----------------------------------------------------------------------
    public void testMinusHoursNearMinimumInstant() {
        Chronology chrono = ISOChronology.getInstance(PLUS_NINE);
        DateTime dt = new DateTime(Long.MIN_VALUE + 1, chrono);
        try {
            dt.minusHours(9);
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    public void testRoundFloorCopyNearMinimumInstant() {
        Chronology chrono = ISOChronology.getInstance(PLUS_NINE);
        DateTime dt = new DateTime(Long.MIN_VALUE + 1, chrono);
        try {
            dt.hourOfDay().roundFloorCopy();
            fail();
        } catch (ArithmeticException ex) {
            // expected
        }
    }

    //-----------------------------------------------------------------------
    public void testNormalArithmeticIsUnaffected() {
        Chronology chrono = ISOChronology.getInstance(PLUS_NINE);
        DateTime dt = new DateTime(2026, 3, 15, 10, 30, 0, 0, chrono);
        assertEquals("2026-03-15T01:30:00.000+09:00", dt.minusHours(9).toString());
        assertEquals("2026-03-15T10:00:00.000+09:00", dt.hourOfDay().roundFloorCopy().toString());
        assertEquals("2026-03-15T11:00:00.000+09:00", dt.hourOfDay().roundCeilingCopy().toString());
        assertEquals("2026-03-15T09:30:00.000+09:00", dt.hourOfDay().addWrapFieldToCopy(-1).toString());
        assertEquals(24, chrono.hours().getDifference(dt.plusDays(1).getMillis(), dt.getMillis()));
        assertEquals(0L, PLUS_NINE.convertLocalToUTC(32400000L, false, 0L));
    }

}
