/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.xml.serialize;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Writer;

import junit.framework.TestCase;

import org.apache.xerces.dom.DocumentImpl;

import org.xml.sax.ContentHandler;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;

import org.w3c.dom.Document;
import org.w3c.dom.DocumentFragment;

public class BaseMarkupSerializerTest extends TestCase {
  
    public void testEndDocumentReportsIndentingWriterFailure() throws Exception {
        final IOException failure = new IOException("Simulated output failure");
        Writer writer = new Writer() {
            public void write(char[] buffer, int offset, int length) {}
            public void flush() throws IOException {
                throw failure;
            }
            public void close() {}
        };
        OutputFormat format = new OutputFormat("xml", "UTF-8", true);
        ContentHandler handler = new XMLSerializer(writer, format).asContentHandler();

        handler.startDocument();
        handler.startElement("", "root", "root", new AttributesImpl());
        handler.endElement("", "root", "root");

        try {
            handler.endDocument();
            fail("Expected endDocument to report the flush failure");
        }
        catch (SAXException e) {
            assertSame(failure, e.getCause());
        }
    }

    public void testTextSerializerUsesOutputFormatEncoding() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        OutputFormat format = new OutputFormat(Method.TEXT, "ISO-8859-1", false);

        DOMSerializer serializer = (DOMSerializer) SerializerFactory
                .getSerializerFactory(Method.TEXT)
                .makeSerializer(out, format);

        Document document = new DocumentImpl();
        DocumentFragment fragment = document.createDocumentFragment();
        fragment.appendChild(document.createTextNode("\u00e9"));

        serializer.serialize(fragment);

        byte[] bytes = out.toByteArray();
        assertEquals("unexpected number of bytes", 1, bytes.length);
        assertEquals("unexpected first byte", 0xE9, bytes[0] & 0xFF);
    }
}
