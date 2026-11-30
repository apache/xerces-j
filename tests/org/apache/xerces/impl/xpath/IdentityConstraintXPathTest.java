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

package org.apache.xerces.impl.xpath;

import junit.framework.TestCase;
import org.apache.xerces.impl.xs.identity.Field;
import org.apache.xerces.impl.xs.identity.Selector;
import org.apache.xerces.util.SymbolTable;

public class IdentityConstraintXPathTest extends TestCase {

    public void testUnprefixedExplicitAxes() throws XPathException {
        new Selector.XPath("child::item", new SymbolTable(), null);
        new Field.XPath("attribute :: id", new SymbolTable(), null);
    }

    public void testPrefixedSelectorAxisIsRejected() throws XPathException {
        try {
            new Selector.XPath("p:child :: item", new SymbolTable(), null);
            fail("Expected a prefixed child axis to be rejected");
        } catch (XPathException e) {
            assertEquals("c-general-xpath", e.getKey());
        }
    }

    public void testPrefixedFieldAxisIsRejected() throws XPathException {
        try {
            new Field.XPath("p:attribute :: id", new SymbolTable(), null);
            fail("Expected a prefixed attribute axis to be rejected");
        } catch (XPathException e) {
            assertEquals("c-general-xpath", e.getKey());
        }
    }
}
