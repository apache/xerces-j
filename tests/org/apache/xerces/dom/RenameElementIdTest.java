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

package org.apache.xerces.dom;

import junit.framework.TestCase;

import org.w3c.dom.Attr;
import org.w3c.dom.Element;

public class RenameElementIdTest extends TestCase {

    public void testReplacementRetainsIdAttributeAndLookup() {
        DocumentImpl document = new DocumentImpl();
        Element parent = document.createElement("parent");
        Element original = document.createElement("original");
        document.appendChild(parent);
        parent.appendChild(original);
        original.setAttribute("id", "before");
        original.setIdAttribute("id", true);
        Attr id = original.getAttributeNode("id");
        assertSame(original, document.getElementById("before"));

        Element replacement = (Element) document.renameNode(original, "urn:test", "t:renamed");

        assertNotSame(original, replacement);
        assertSame(id, replacement.getAttributeNode("id"));
        assertTrue(id.isId());
        assertSame(replacement, document.getElementById("before"));

        id.setValue("after");
        assertNull(document.getElementById("before"));
        assertSame(replacement, document.getElementById("after"));
    }
}
