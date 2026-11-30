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
import org.w3c.dom.DocumentFragment;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public class AdoptNodeUserDataTest extends TestCase {

    public void testAdoptElementPreservesDescendantAndAttributeData() {
        DocumentImpl source = new DocumentImpl();
        DocumentImpl target = new DocumentImpl();
        Element root = source.createElement("root");
        Element child = source.createElement("child");
        source.appendChild(root);
        root.appendChild(child);
        child.setAttribute("name", "value");
        Attr attr = child.getAttributeNode("name");
        Node attrText = attr.getFirstChild();

        Node[] nodes = {root, child, attr, attrText};
        for (int i = 0; i < nodes.length; i++) {
            nodes[i].setUserData("index", Integer.valueOf(i), null);
        }
        assertSame(root, target.adoptNode(root));
        for (int i = 0; i < nodes.length; i++) {
            assertSame(target, nodes[i].getOwnerDocument());
            assertEquals(Integer.valueOf(i), nodes[i].getUserData("index"));
        }
        for (Node node : nodes) {
            assertNull(source.getUserDataRecord(node));
        }
    }

    public void testAdoptFragmentWithoutUserDataOnRoot() {
        DocumentImpl source = new DocumentImpl();
        DocumentImpl target = new DocumentImpl();
        DocumentFragment fragment = source.createDocumentFragment();
        Node child = fragment.appendChild(source.createTextNode("text"));
        Object data = new Object();
        child.setUserData("marker", data, null);

        assertSame(fragment, target.adoptNode(fragment));
        assertSame(data, child.getUserData("marker"));
        assertSame(fragment, source.adoptNode(fragment));
        assertSame(data, child.getUserData("marker"));
        assertNull(target.getUserDataRecord(child));
    }
}
