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

import junit.framework.TestCase;

import org.xml.sax.SAXParseException;

public class SubstitutionGroupRestrictionTest extends TestCase {

    public void testOptionalSubstituteInOptionalSequence() throws Exception {
        compile("0", "1", "0", "1", "0", "1");
        compile("0", "1", "1", "1", "0", "1");
    }

    public void testRepeatedSubstituteRestrictsUnboundedHead() throws Exception {
        compile("1", "unbounded", "1", "7", "1", "unbounded");
    }

    public void testSubstituteCannotWidenHeadOccurrenceRange() throws Exception {
        try {
            compile("1", "1", "1", "2", "0", "1");
            fail("Expected a particle restriction error");
        } catch (SAXParseException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().startsWith("rcase-Recurse.2:"));
        }
    }

    private void compile(String headMin, String headMax, String substituteMin, String substituteMax,
            String baseMin, String baseMax) throws Exception {
        String schema = "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema' "
                + "targetNamespace='urn:test' xmlns:t='urn:test'>"
                + "<xs:element name='head'/><xs:element name='member' substitutionGroup='t:head'/>"
                + "<xs:element name='tail'/>"
                + "<xs:complexType name='Base'>" + sequence("head", headMin, headMax, baseMin, baseMax)
                + "</xs:complexType><xs:complexType name='Derived'><xs:complexContent>"
                + "<xs:restriction base='t:Base'>" + sequence("member", substituteMin, substituteMax, "1", "1")
                + "</xs:restriction></xs:complexContent></xs:complexType></xs:schema>";
        new XMLSchemaFactory().newSchema(new StreamSource(new StringReader(schema)));
    }

    private String sequence(String element, String min, String max, String sequenceMin, String sequenceMax) {
        return "<xs:sequence minOccurs='" + sequenceMin + "' maxOccurs='" + sequenceMax + "'>"
                + "<xs:element ref='t:" + element + "' minOccurs='" + min + "' maxOccurs='" + max + "'/>"
                + "<xs:element ref='t:tail'/></xs:sequence>";
    }
}
