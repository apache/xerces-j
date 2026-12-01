/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.xerces.impl.xpath.regex;

import junit.framework.TestCase;

public class RegularExpressionZeroWidthTest extends TestCase {

    public void testNonGreedyClosureOfNullableChildTerminates() throws Exception {
        assertNoMatch("(a?)*?b", "ac");
    }

    public void testNonGreedyClosureOfNullableUnionTerminates() throws Exception {
        assertNoMatch("(a?|)*?b", "ac");
    }

    public void testNonGreedyClosureBacktracksBetweenCaptureStates() throws Exception {
        assertTrue(new RegularExpression("^(a|aa)a*?b\\1$").matches("aaabaa"));
    }

    private void assertNoMatch(final String pattern, final String target) throws Exception {
        final boolean[] result = new boolean[] {true};
        final Exception[] failure = new Exception[1];
        Thread thread = new Thread(new Runnable() {
            public void run() {
                try {
                    RegularExpression expression = new RegularExpression(pattern);
                    result[0] = expression.matches(target);
                }
                catch (Exception e) {
                    failure[0] = e;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
        thread.join(2000);
        if (thread.isAlive()) {
            fail("regular expression did not finish matching " + target);
        }
        if (failure[0] != null) {
            throw failure[0];
        }
        assertFalse(result[0]);
    }
}
