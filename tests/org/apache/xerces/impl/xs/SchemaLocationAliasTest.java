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

package org.apache.xerces.impl.xs;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import javax.xml.transform.stream.StreamSource;

import junit.framework.TestCase;

import org.apache.xerces.dom.DOMInputImpl;
import org.apache.xerces.jaxp.validation.XMLSchemaFactory;
import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;

public class SchemaLocationAliasTest extends TestCase {
    private static final String SCHEMA_START =
            "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>";

    public void testIncludesWithEquivalentAbsoluteLocations() throws Exception {
        XMLSchemaFactory factory = new XMLSchemaFactory();
        factory.setResourceResolver(new LSResourceResolver() {
            public LSInput resolveResource(String type, String namespace, String publicId,
                    String systemId, String baseURI) {
                return new DOMInputImpl(publicId, systemId, baseURI, new StringReader(
                        SCHEMA_START + "<xs:element name='item' type='xs:string'/></xs:schema>"), null);
            }
        });
        factory.newSchema(new StreamSource(new StringReader(SCHEMA_START
                + "<xs:include schemaLocation='https://example.invalid/schemas/./common.xsd'/>"
                + "<xs:include schemaLocation='https://example.invalid/schemas/common.xsd'/>"
                + "</xs:schema>"), "https://example.invalid/schemas/root.xsd"));
    }

    public void testMutualIncludesAreAllowed() throws Exception {
        XMLSchemaFactory factory = factoryWithResolver(new String[] {
                "https://example.invalid/schemas/a.xsd", SCHEMA_START
                        + "<xs:include schemaLocation='b.xsd'/></xs:schema>",
                "https://example.invalid/schemas/b.xsd", SCHEMA_START
                        + "<xs:include schemaLocation='a.xsd'/></xs:schema>" });
        factory.newSchema(new StreamSource(new StringReader(SCHEMA_START
                + "<xs:include schemaLocation='b.xsd'/></xs:schema>"),
                "https://example.invalid/schemas/a.xsd"));
    }

    public void testCircularRedefineReportsError() throws Exception {
        XMLSchemaFactory factory = factoryWithResolver(new String[] {
                "https://example.invalid/schemas/a.xsd", SCHEMA_START
                        + redefine("b.xsd", "T") + "</xs:schema>",
                "https://example.invalid/schemas/b.xsd", SCHEMA_START
                        + redefine("a.xsd", "T") + "</xs:schema>" });
        final List<String> errors = new ArrayList<String>();
        factory.setErrorHandler(new ErrorHandler() {
            public void warning(SAXParseException exception) {
            }
            public void error(SAXParseException exception) {
                errors.add(exception.getMessage());
            }
            public void fatalError(SAXParseException exception) {
                errors.add(exception.getMessage());
            }
        });
        factory.newSchema(new StreamSource(new StringReader(SCHEMA_START
                + redefine("b.xsd", "T") + "</xs:schema>"),
                "https://example.invalid/schemas/a.xsd"));
        assertTrue(errors.toString(), errors.toString().contains("src-redefine-cycle"));
    }

    private static String redefine(String location, String name) {
        return "<xs:redefine schemaLocation='" + location + "'><xs:simpleType name='" + name
                + "'><xs:restriction base='xs:string'/></xs:simpleType></xs:redefine>";
    }

    private static XMLSchemaFactory factoryWithResolver(final String[] schemas) {
        XMLSchemaFactory factory = new XMLSchemaFactory();
        factory.setResourceResolver(new LSResourceResolver() {
            public LSInput resolveResource(String type, String namespace, String publicId,
                    String systemId, String baseURI) {
                for (int i = 0; i < schemas.length; i += 2) {
                    if (schemas[i].equals(systemId) || systemId.endsWith(schemas[i].substring(schemas[i].lastIndexOf('/') + 1))) {
                        return new DOMInputImpl(publicId, systemId, baseURI,
                                new StringReader(schemas[i + 1]), null);
                    }
                }
                return null;
            }
        });
        return factory;
    }
}
