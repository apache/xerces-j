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

import javax.xml.transform.stream.StreamSource;

import junit.framework.TestCase;

import org.apache.xerces.dom.DOMInputImpl;
import org.apache.xerces.jaxp.validation.XMLSchemaFactory;
import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;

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
}
