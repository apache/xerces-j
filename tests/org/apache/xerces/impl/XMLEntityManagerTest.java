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

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import junit.framework.TestCase;

import org.apache.xerces.parsers.SAXParser;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

public class XMLEntityManagerTest extends TestCase {

    public void testRejectsEncodingDeclarationThatConflictsWithUtf8Bom() throws Exception {
        try {
            parseUtf8BomDocument("iso-8859-1");
            fail("A UTF-8 BOM conflicts with an ISO-8859-1 encoding declaration");
        }
        catch (SAXException expected) {
            // Expected: XML 1.0 section 4.3.3 makes the mismatch a fatal error.
        }
    }

    public void testAcceptsEncodingDeclarationThatMatchesUtf8Bom() throws Exception {
        parseUtf8BomDocument("UTF-8");
    }

    private static void parseUtf8BomDocument(String encoding) throws Exception {
        byte[] declaration = ("<?xml version='1.0' encoding='" + encoding + "'?><root/>")
                .getBytes(StandardCharsets.US_ASCII);
        byte[] document = new byte[3 + declaration.length];
        document[0] = (byte) 0xEF;
        document[1] = (byte) 0xBB;
        document[2] = (byte) 0xBF;
        System.arraycopy(declaration, 0, document, 3, declaration.length);
        new SAXParser().parse(new InputSource(new ByteArrayInputStream(document)));
    }
}
