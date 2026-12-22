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

package org.apache.xerces.impl.dtd;

import java.io.StringReader;

import junit.framework.TestCase;

import org.apache.xerces.parsers.SAXParser;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

public class XMLDTDProcessorValidationTest extends TestCase {

    public void testReportsDuplicateElementDeclaration() throws Exception {
        assertSingleValidationError("<!DOCTYPE root ["
                + "<!ELEMENT root EMPTY><!ELEMENT root EMPTY>]><root/>",
                "declared more than once");
    }

    public void testReportsDuplicateMixedContentType() throws Exception {
        assertSingleValidationError("<!DOCTYPE root ["
                + "<!ELEMENT root (#PCDATA|child|child)*><!ELEMENT child EMPTY>]><root/>",
                "already specified");
    }

    private void assertSingleValidationError(String document, String messageFragment)
            throws Exception {
        SAXParser parser = new SAXParser();
        parser.setFeature("http://xml.org/sax/features/validation", true);
        final SAXParseException[] error = new SAXParseException[1];
        parser.setErrorHandler(new DefaultHandler() {
            @Override
            public void error(SAXParseException exception) {
                assertNull("Unexpected second validation error", error[0]);
                error[0] = exception;
            }
        });
        parser.parse(new InputSource(new StringReader(document)));
        assertNotNull("Expected DTD validation error", error[0]);
        assertTrue(error[0].getMessage(), error[0].getMessage().contains(messageFragment));
    }
}
