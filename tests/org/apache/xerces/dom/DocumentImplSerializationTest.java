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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Vector;

import junit.framework.TestCase;

import org.w3c.dom.events.Event;
import org.w3c.dom.events.EventListener;

public class DocumentImplSerializationTest extends TestCase {

    public void testDeserializationSeparatesLegacySharedListenerEntries() throws Exception {
        DocumentImpl document = new DocumentImpl();
        ElementImpl root = (ElementImpl) document.createElement("root");
        ElementImpl first = (ElementImpl) document.createElement("first");
        ElementImpl second = (ElementImpl) document.createElement("second");
        root.appendChild(first);
        root.appendChild(second);
        document.appendChild(root);

        SerializableListener listener = new SerializableListener();
        document.addEventListener(first, "event", listener, false);
        document.addEventListener(second, "event", listener, false);
        ArrayList<DocumentImpl.LEntry> firstListeners = document.getEventListeners(first);
        Vector<DocumentImpl.LEntry> legacyFirstListeners = new Vector<>();
        legacyFirstListeners.add(firstListeners.get(0));
        Vector<DocumentImpl.LEntry> legacySecondListeners = new Vector<>();
        legacySecondListeners.add(firstListeners.get(0));
        document.eventListeners.put(first, legacyFirstListeners);
        document.eventListeners.put(second, legacySecondListeners);

        DocumentImpl restored = roundTrip(document);
        ElementImpl restoredRoot = (ElementImpl) restored.getDocumentElement();
        ElementImpl restoredFirst = (ElementImpl) restoredRoot.getFirstChild();
        ElementImpl restoredSecond = (ElementImpl) restoredFirst.getNextSibling();
        ArrayList<DocumentImpl.LEntry> restoredFirstListeners = restored.getEventListeners(restoredFirst);
        ArrayList<DocumentImpl.LEntry> restoredSecondListeners = restored.getEventListeners(restoredSecond);
        DocumentImpl.LEntry firstEntry = restoredFirstListeners.get(0);
        DocumentImpl.LEntry secondEntry = restoredSecondListeners.get(0);

        assertNotSame(firstEntry, secondEntry);
        restored.removeEventListener(restoredFirst, "event", firstEntry.listener, false);
        assertTrue(firstEntry.removed);
        assertFalse(secondEntry.removed);
    }

    private static DocumentImpl roundTrip(DocumentImpl document) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ObjectOutputStream output = new ObjectOutputStream(bytes);
        output.writeObject(document);
        output.close();
        ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()));
        DocumentImpl result = (DocumentImpl) input.readObject();
        input.close();
        return result;
    }

    private static final class SerializableListener implements EventListener, Serializable {
        private static final long serialVersionUID = 1L;

        public void handleEvent(Event event) {
        }
    }
}
