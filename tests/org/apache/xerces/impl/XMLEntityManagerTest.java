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
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import org.xml.sax.SAXException;

public class XMLEntityManagerTest extends TestCase {

    public void testRejectsEncodingDeclarationThatConflictsWithUtf8Bom() throws Exception {
        assertEncodingMismatch(utf8Bom("<?xml version='1.0' encoding='iso-8859-1'?><root/>"));
    }

    public void testAcceptsEncodingDeclarationThatMatchesUtf8Bom() throws Exception {
        parse(utf8Bom("<?xml version='1.0' encoding='UTF-8'?><root/>"));
    }

    public void testAcceptsJavaUtf8AliasWhenEnabled() throws Exception {
        SAXParser parser = new SAXParser();
        parser.setFeature("http://apache.org/xml/features/allow-java-encodings", true);
        parse(parser, utf8Bom("<?xml version='1.0' encoding='UTF8'?><root/>"));
    }

    public void testUtf16BomDeclarations() throws Exception {
        parse(utf16Bom("UTF-16", true));
        parse(utf16Bom("UTF-16", false));
        parse(utf16Bom("ISO-10646-UCS-2", true));
        assertEncodingMismatch(utf16Bom("UTF-8", true));
        assertEncodingMismatch(utf16Bom("UTF-8", false));
    }

    public void testExternalDtdTextDeclarationRejectsConflictingBom() throws Exception {
        final byte[] dtd = utf8Bom("<?xml version='1.0' encoding='iso-8859-1'?><!ELEMENT root ANY>");
        assertEncodingMismatch("<!DOCTYPE root SYSTEM 'external.dtd'><root/>", "external.dtd", dtd);
    }

    public void testExternalGeneralEntityTextDeclarationRejectsConflictingBom() throws Exception {
        final byte[] entity = utf8Bom("<?xml version='1.0' encoding='iso-8859-1'?>text");
        assertEncodingMismatch("<!DOCTYPE root [<!ENTITY external SYSTEM 'external.ent'>]><root>&external;</root>",
                "external.ent", entity);
    }

    private static byte[] utf8Bom(String declaration) {
        byte[] bytes = declaration.getBytes(StandardCharsets.US_ASCII);
        byte[] document = new byte[3 + bytes.length];
        document[0] = (byte) 0xEF;
        document[1] = (byte) 0xBB;
        document[2] = (byte) 0xBF;
        System.arraycopy(bytes, 0, document, 3, bytes.length);
        return document;
    }

    private static byte[] utf16Bom(String encoding, boolean bigEndian) {
        byte[] bytes = ("<?xml version='1.0' encoding='" + encoding + "'?><root/>")
                .getBytes(bigEndian ? StandardCharsets.UTF_16BE : StandardCharsets.UTF_16LE);
        byte[] document = new byte[2 + bytes.length];
        document[0] = (byte) (bigEndian ? 0xFE : 0xFF);
        document[1] = (byte) (bigEndian ? 0xFF : 0xFE);
        System.arraycopy(bytes, 0, document, 2, bytes.length);
        return document;
    }

    private static void parse(byte[] document) throws Exception {
        parse(new SAXParser(), document);
    }

    private static void parse(SAXParser parser, byte[] document) throws Exception {
        parser.parse(new InputSource(new ByteArrayInputStream(document)));
    }

    private static void assertEncodingMismatch(byte[] document) throws Exception {
        try {
            parse(document);
            fail("Expected an encoding mismatch");
        }
        catch (SAXParseException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("does not match the encoding"));
        }
    }

    private static void assertEncodingMismatch(String document, final String systemId, final byte[] entity)
            throws Exception {
        SAXParser parser = new SAXParser();
        parser.setEntityResolver(new EntityResolver() {
            public InputSource resolveEntity(String publicId, String requestedSystemId) {
                if (requestedSystemId.endsWith(systemId)) {
                    return new InputSource(new ByteArrayInputStream(entity));
                }
                return null;
            }
        });
        assertEncodingMismatch(parser, document);
    }

    private static void assertEncodingMismatch(SAXParser parser, String document) throws Exception {
        try {
            parser.parse(new InputSource(new ByteArrayInputStream(document.getBytes(StandardCharsets.US_ASCII))));
            fail("Expected an encoding mismatch");
        }
        catch (SAXParseException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("does not match the encoding"));
        }
    }
}
