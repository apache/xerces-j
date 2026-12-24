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

package org.apache.xerces.jaxp.validation;

import java.io.StringReader;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;

import junit.framework.TestCase;

import org.xml.sax.SAXParseException;

public class EmptyChoiceTest extends TestCase {

    public void testRequiredEmptyChoiceRejectsEmptyContent() throws Exception {
        assertInvalidContent(compile("<xs:choice minOccurs='1'/>"), "<root/>", "cvc-complex-type.2.4.b");
    }

    public void testRequiredEmptyChoiceInSequenceRejectsContent() throws Exception {
        Schema schema = compile("<xs:sequence><xs:element name='child'/><xs:choice/></xs:sequence>");
        assertInvalidContent(schema, "<root><child/></root>", "cvc-complex-type.2.4.d");
        assertInvalidContent(schema, "<root/>", "cvc-complex-type.2.4.b");
    }

    public void testOptionalEmptyChoiceAcceptsEmptyContent() throws Exception {
        compile("<xs:choice minOccurs='0'/>").newValidator().validate(source("<root/>"));
    }

    public void testImpossibleChoiceBranchDoesNotMakeOtherBranchOptional() throws Exception {
        Schema schema = compile("<xs:choice><xs:choice/><xs:element name='child'/></xs:choice>");
        schema.newValidator().validate(source("<root><child/></root>"));
        assertInvalidContent(schema, "<root/>", "cvc-complex-type.2.4.b");
    }

    public void testRepeatedSequenceWithRequiredEmptyChoiceRejectsEmptyContent() throws Exception {
        Schema schema = compile("<xs:sequence minOccurs='2' maxOccurs='2'>"
                + "<xs:element name='child'/><xs:choice/></xs:sequence>");
        assertInvalidContent(schema, "<root/>", "cvc-complex-type.2.4.b");
        assertInvalidContent(schema, "<root><child/><child/></root>", "cvc-complex-type.2.4.d");
    }

    private Schema compile(String contentModel) throws Exception {
        return new XMLSchemaFactory().newSchema(source(
                "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
                + "<xs:element name='root'><xs:complexType>" + contentModel
                + "</xs:complexType></xs:element></xs:schema>"));
    }

    private void assertInvalidContent(Schema schema, String instance, String errorCode) throws Exception {
        try {
            schema.newValidator().validate(source(instance));
            fail("Expected " + errorCode);
        } catch (SAXParseException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().startsWith(errorCode + ":"));
        }
    }

    private StreamSource source(String xml) {
        return new StreamSource(new StringReader(xml));
    }
}
