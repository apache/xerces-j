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

package org.apache.xerces.dom.serialize;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;

import junit.framework.TestCase;
import org.apache.xerces.dom.DOMImplementationImpl;
import org.apache.xerces.dom.DOMOutputImpl;
import org.apache.xerces.dom.DocumentImpl;
import org.apache.xml.serialize.OutputFormat;
import org.apache.xml.serialize.Serializer;
import org.apache.xml.serialize.SerializerFactory;
import org.w3c.dom.DOMConfiguration;
import org.w3c.dom.DOMError;
import org.w3c.dom.DOMErrorHandler;
import org.w3c.dom.Element;
import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSOutput;
import org.w3c.dom.ls.LSSerializer;

/**
 * Tests that original behavior of XMLSerializer is not broken.
 * The namespace fixup is only performed with DOMWriter.
 * 
 * @author Elena Litani, IBM
 * @version $Id$
 */
public class XmlnsSerializationTest extends TestCase implements DOMErrorHandler {

    private final StringBuilder diagnostics = new StringBuilder();

      public void testXmlnsSerialization() throws Exception {
            // Create a document.
            DocumentImpl document = new DocumentImpl();
            document.setXmlEncoding("utf-8");
            // Create an element with a default namespace declaration.
            Element outerNode = document.createElement("outer");
            outerNode.setAttribute("xmlns", "myuri:");
            document.appendChild(outerNode);

            // Create an inner element with no further namespace declaration.
            Element innerNode = document.createElement("inner");
            outerNode.appendChild(innerNode);

            // DOM is complete, now serialize it.
            Writer writer = new StringWriter();
            OutputFormat format = new OutputFormat();
            format.setEncoding("utf-8");
            Serializer serializer = SerializerFactory.getSerializerFactory("xml").makeSerializer(writer, format);
            serializer.asDOMSerializer().serialize(document);
            String output = writer.toString();
            assertTrue("Should contain outer element", output.contains("outer"));
            assertTrue("Should contain inner element", output.contains("inner"));

            LSSerializer domWriter = ((DOMImplementationLS)DOMImplementationImpl.getDOMImplementation()).createLSSerializer();
            DOMConfiguration config = domWriter.getDomConfig();
            config.setParameter("error-handler", this);
            config.setParameter("namespaces", Boolean.FALSE);
            LSOutput dOut = new DOMOutputImpl();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            dOut.setByteStream(baos);
            boolean written = domWriter.write(document, dOut);
            assertEquals("Unexpected DOM serializer diagnostics", "", diagnostics.toString());
            assertTrue("DOMWriter should report successful serialization", written);
            output = baos.toString("utf-8");
            assertTrue("DOMWriter output should contain outer", output.contains("outer"));
            assertTrue("DOMWriter output should contain inner", output.contains("inner"));
      }

    @Override
    public boolean handleError(DOMError error) {
        diagnostics.append(error.getMessage()).append('\n');
        return true;
    }
}
