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

package schema.whitespace;

import junit.framework.TestCase;

import org.apache.xerces.impl.Constants;
import org.apache.xerces.impl.xs.XSLoaderImpl;
import org.apache.xerces.xs.XSElementDeclaration;
import org.apache.xerces.xs.XSModel;
import org.apache.xerces.xs.XSTypeDefinition;
import org.w3c.dom.DOMError;
import org.w3c.dom.DOMErrorHandler;

/**
 * Tests whitespace normalization of schema component names. The value of a
 * schema component's name attribute is an NCName, whose whitespace facet is
 * collapse, so leading and trailing whitespace must be removed.
 */
public class SchemaWhitespaceNormalizationTest extends TestCase {

    private XSLoaderImpl fLoader;

    /**
     * @see junit.framework.TestCase#setUp()
     */
    protected void setUp() throws Exception {
        fLoader = new XSLoaderImpl();
        fLoader.getConfig().setParameter(Constants.XERCES_FEATURE_PREFIX + Constants.SCHEMA_FULL_CHECKING, Boolean.TRUE);
        fLoader.getConfig().setParameter("error-handler", new DOMErrorHandler() {
            public boolean handleError(final DOMError error) {
                fail(error.getMessage());
                return false;
            }
        });
    }

    /**
     * @see junit.framework.TestCase#tearDown()
     */
    protected void tearDown() throws Exception {
        fLoader = null;
    }

    public void testForwardReferenceWithWhitespace() throws Exception {
        checkModel(loadSchema("schema-forward-reference.xsd"));
    }

    public void testBackwardReferenceWithWhitespace() throws Exception {
        checkModel(loadSchema("schema-backward-reference.xsd"));
    }

    private void checkModel(final XSModel model) {
        XSElementDeclaration element = model.getElementDeclaration("Element1",
                "http://www.example.org/forwardReference");
        assertNotNull("Element declaration was not found", element);
        XSTypeDefinition type = element.getTypeDefinition();
        assertNotNull("Element type was not resolved", type);
        assertEquals("customType", type.getName());
    }

    private XSModel loadSchema(final String name) {
        return fLoader.loadURI(getClass().getResource(name).toString());
    }

}
