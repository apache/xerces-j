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

package org.apache.xerces.impl.xs.identity;

import java.io.StringReader;

import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;

import junit.framework.TestCase;

import org.apache.xerces.jaxp.validation.XMLSchemaFactory;
import org.xml.sax.SAXParseException;

public class IdentityConstraintUnionTest extends TestCase {

    public void testNestedKeySelectorInEitherOrder() throws Exception {
        for (String selector : new String[] {"group|group/item", "group/item|group"}) {
            Schema schema = compile(
                    "<xs:element name='group'><xs:complexType><xs:sequence>"
                    + "<xs:element name='item' maxOccurs='unbounded'><xs:complexType>"
                    + "<xs:attribute name='id' type='xs:string' use='required'/>"
                    + "</xs:complexType></xs:element></xs:sequence>"
                    + "<xs:attribute name='id' type='xs:string' use='required'/>"
                    + "</xs:complexType></xs:element>"
                    + "<xs:element name='ref' type='xs:string'/>",
                    "<xs:key name='ids'><xs:selector xpath='" + selector + "'/>"
                    + "<xs:field xpath='@id'/></xs:key>"
                    + "<xs:keyref name='refs' refer='ids'><xs:selector xpath='ref'/>"
                    + "<xs:field xpath='.'/></xs:keyref>");
            for (String items : new String[] {
                    "<item id='first'/><item id='second'/>",
                    "<item id='second'/><item id='first'/>"}) {
                String group = "<group id='parent'>" + items + "</group>";
                validate(schema, group + "<ref>second</ref>");
                validate(schema, group + "<ref>parent</ref>");
                assertInvalid(schema, group + "<ref>absent</ref>", "cvc-identity-constraint.4.3");
            }
        }
    }

    public void testOverlappingFieldBranchesMatchSameElementOnce() throws Exception {
        Schema schema = compile(
                "<xs:element name='item' type='xs:string' maxOccurs='unbounded'/>",
                "<xs:key name='ids'><xs:selector xpath='.'/><xs:field xpath='item|*'/></xs:key>");
        validate(schema, "<item>first</item>");
        assertInvalid(schema, "<item>first</item><item>second</item>", "cvc-identity-constraint.3");
    }

    public void testUniqueWithMultiFieldAttributeAndElementUnions() throws Exception {
        Schema schema = compile(
                "<xs:element name='row' maxOccurs='unbounded'><xs:complexType><xs:choice>"
                + "<xs:element name='id' type='xs:string'/>"
                + "<xs:element name='meta'><xs:complexType><xs:sequence>"
                + "<xs:element name='id' type='xs:string'/></xs:sequence>"
                + "<xs:attribute name='kind' type='xs:string' use='required'/>"
                + "</xs:complexType></xs:element></xs:choice>"
                + "<xs:attribute name='kind' type='xs:string'/>"
                + "</xs:complexType></xs:element>",
                "<xs:unique name='ids'><xs:selector xpath='row'/>"
                + "<xs:field xpath='id|meta/id'/><xs:field xpath='@kind|meta/@kind'/>"
                + "</xs:unique>");
        validate(schema, "<row kind='outer'><id>one</id></row>"
                + "<row><meta kind='inner'><id>two</id></meta></row>");
        assertInvalid(schema, "<row kind='outer'><id>one</id></row>"
                + "<row kind='outer'><id>one</id></row>", "cvc-identity-constraint.4.1");
    }

    public void testUniqueWithDescendantAndAttributeUnionBranches() throws Exception {
        Schema schema = compile(
                "<xs:element name='group'><xs:complexType><xs:choice maxOccurs='unbounded'>"
                + "<xs:element name='item'><xs:complexType><xs:attribute name='id' type='xs:string' use='required'/>"
                + "</xs:complexType></xs:element>"
                + "<xs:element name='nested'><xs:complexType><xs:sequence>"
                + "<xs:element name='item'><xs:complexType><xs:attribute name='id' type='xs:string' use='required'/>"
                + "</xs:complexType></xs:element></xs:sequence></xs:complexType></xs:element>"
                + "</xs:choice></xs:complexType></xs:element>",
                "<xs:unique name='ids'><xs:selector xpath='.//item|group/item'/>"
                + "<xs:field xpath='@id|@missing'/></xs:unique>");
        validate(schema, "<group><item id='one'/><nested><item id='two'/></nested></group>");
        assertInvalid(schema, "<group><item id='one'/><nested><item id='one'/></nested></group>",
                "cvc-identity-constraint.4.1");
    }

    private static Schema compile(String children, String constraints) throws Exception {
        return new XMLSchemaFactory().newSchema(new StreamSource(new StringReader(
                "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
                + "<xs:element name='root'><xs:complexType><xs:sequence>"
                + children + "</xs:sequence></xs:complexType>" + constraints
                + "</xs:element></xs:schema>")));
    }

    private static void validate(Schema schema, String content) throws Exception {
        schema.newValidator().validate(new StreamSource(new StringReader("<root>" + content + "</root>")));
    }

    private static void assertInvalid(Schema schema, String content, String error) throws Exception {
        try {
            validate(schema, content);
            fail("Expected " + error);
        } catch (SAXParseException e) {
            assertTrue(e.getMessage(), e.getMessage().startsWith(error + ":"));
        }
    }
}
