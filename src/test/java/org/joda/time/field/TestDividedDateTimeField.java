/*
 *  Copyright 2001-2005 Stephen Colebourne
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
package org.joda.time.field;

import junit.framework.TestCase;
import junit.framework.TestSuite;

import org.joda.time.DateTime;
import org.joda.time.DateTimeField;
import org.joda.time.DateTimeZone;
import org.joda.time.chrono.ISOChronology;

/**
 * This class is a Junit unit test for DividedDateTimeField.
 *
 * @author Stephen Colebourne
 */
public class TestDividedDateTimeField extends TestCase {

    private static final DateTimeField CENTURY_OF_ERA =
        ISOChronology.getInstanceUTC().centuryOfEra();

    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }

    public static TestSuite suite() {
        return new TestSuite(TestDividedDateTimeField.class);
    }

    public TestDividedDateTimeField(String name) {
        super(name);
    }

    //-----------------------------------------------------------------------
    public void test_remainder_long() {
        long startOfCentury = new DateTime(2000, 1, 1, 0, 0, 0, 0, DateTimeZone.UTC).getMillis();
        long endOfCentury = new DateTime(1999, 12, 31, 23, 59, 59, 999, DateTimeZone.UTC).getMillis();
        long midCentury = new DateTime(2043, 2, 8, 6, 40, 20, 600, DateTimeZone.UTC).getMillis();

        assertEquals(0L, CENTURY_OF_ERA.remainder(startOfCentury));
        assertEquals(3155673599999L, CENTURY_OF_ERA.remainder(endOfCentury));
        assertEquals(1360305620600L, CENTURY_OF_ERA.remainder(midCentury));
        assertEquals(2208988800000L, CENTURY_OF_ERA.remainder(0L));
    }

    //-----------------------------------------------------------------------
    public void test_remainder_matchesRoundFloor() {
        for (int year = 1890; year < 2110; year++) {
            long instant = new DateTime(year, 5, 17, 13, 45, 12, 345, DateTimeZone.UTC).getMillis();
            assertEquals("year " + year,
                instant - CENTURY_OF_ERA.roundFloor(instant),
                CENTURY_OF_ERA.remainder(instant));
        }
    }

    //-----------------------------------------------------------------------
    public void test_remainder_property() {
        DateTime dt = new DateTime(2043, 2, 8, 6, 40, 20, 600, DateTimeZone.UTC);
        assertEquals(1360305620600L, dt.centuryOfEra().remainder());
    }

}
