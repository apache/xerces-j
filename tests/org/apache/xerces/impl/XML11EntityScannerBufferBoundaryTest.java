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

package org.apache.xerces.impl;

import java.io.IOException;
import java.io.Reader;

import junit.framework.TestCase;

import org.apache.xerces.util.SymbolTable;
import org.apache.xerces.xni.XMLString;

/**
 * Tests that XML 1.1 scanning does not repeat buffered characters when a
 * reload at the end of the buffer makes no progress.
 */
public class XML11EntityScannerBufferBoundaryTest extends TestCase {

    public void testScanContentDoesNotRepeatTrailingCarriageReturn() throws Exception {
        Fixture fixture = new Fixture("abc\r", 3);
        XMLString content = new XMLString();
        int next = fixture.scanner.scanContent(content);
        assertEquals(-1, next);
        assertEquals("\n", content.toString());
    }

    public void testScanLiteralDoesNotRepeatTrailingCarriageReturn() throws Exception {
        Fixture fixture = new Fixture("ab\r", 2);
        XMLString content = new XMLString();
        int next = fixture.scanner.scanLiteral('"', content);
        assertEquals(-1, next);
        assertEquals("\n", content.toString());
    }

    private static final class Fixture {
        private final XML11EntityScanner scanner;
        private final XMLEntityManager.ScannedEntity entity;

        private Fixture(String buffered, int position) {
            XMLEntityManager manager = new XMLEntityManager();
            scanner = new XML11EntityScanner();
            scanner.reset(new SymbolTable(), manager, new XMLErrorReporter());
            entity = manager.new ScannedEntity("buffer-boundary", null, null,
                    new ZeroLengthReader(), null, null, false, true, true);
            scanner.setCurrentEntity(entity);
            entity.ch = new char[64];
            buffered.getChars(0, buffered.length(), entity.ch, 0);
            entity.count = buffered.length();
            entity.position = position;
            entity.startPosition = 0;
        }
    }

    private static final class ZeroLengthReader extends Reader {
        public int read(char[] ch, int offset, int length) throws IOException {
            return 0;
        }

        public void close() throws IOException {
        }
    }
}
