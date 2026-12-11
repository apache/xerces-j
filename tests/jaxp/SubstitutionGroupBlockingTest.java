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

package jaxp;

import java.io.StringReader;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Validator;

import junit.framework.TestCase;

import org.apache.xerces.jaxp.validation.XMLSchemaFactory;
import org.xml.sax.SAXParseException;

public class SubstitutionGroupBlockingTest extends TestCase {

    public void testBlockDefaultAllowsAffiliationButRejectsSubstitution() throws Exception {
        Validator validator = newValidator(" blockDefault='#all'");
        validator.validate(source("<root><head/></root>"));

        try {
            validator.validate(source("<root><member/></root>"));
            fail("Expected the head's substitution block to reject the member");
        }
        catch (SAXParseException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().startsWith("cvc-complex-type.2.4.a:"));
        }
    }

    public void testMemberCanSubstituteForUnblockedHead() throws Exception {
        newValidator("").validate(source("<root><member/></root>"));
    }

    private static Validator newValidator(String schemaAttributes) throws Exception {
        String schema = "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'" + schemaAttributes + ">"
                + "<xs:element name='head'/>"
                + "<xs:element name='member' substitutionGroup='head'/>"
                + "<xs:element name='root'><xs:complexType><xs:sequence>"
                + "<xs:element ref='head'/>"
                + "</xs:sequence></xs:complexType></xs:element>"
                + "</xs:schema>";
        return new XMLSchemaFactory().newSchema(source(schema)).newValidator();
    }

    private static StreamSource source(String xml) {
        return new StreamSource(new StringReader(xml));
    }
}
