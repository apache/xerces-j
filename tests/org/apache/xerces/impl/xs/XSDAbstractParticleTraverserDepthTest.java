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

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import junit.framework.TestCase;

import org.apache.xerces.impl.xs.models.CMBuilder;
import org.apache.xerces.impl.xs.models.CMNodeFactory;

/**
 * Tests that deeply nested schema particles do not exhaust the stack.
 */
public class XSDAbstractParticleTraverserDepthTest extends TestCase {

    private static final int DEPTH = 5000;

    public void testDeeplyNestedSequencesDoNotOverflowStack() throws Exception {
        assertNotNull(newSchema(nestedModelGroupSchema("sequence", DEPTH)));
    }

    public void testDeeplyNestedChoicesDoNotOverflowStack() throws Exception {
        assertNotNull(newSchema(nestedModelGroupSchema("choice", DEPTH)));
    }

    public void testContentModelBuilderSkipsDeepSingleChildGroups() {
        XSParticleDecl leaf = new XSParticleDecl();
        leaf.fType = XSParticleDecl.PARTICLE_ELEMENT;
        leaf.fValue = new XSElementDecl();
        XSParticleDecl particle = leaf;
        for (int i = 0; i < 12000; i++) {
            short compositor = i % 2 == 0
                    ? XSModelGroupImpl.MODELGROUP_SEQUENCE : XSModelGroupImpl.MODELGROUP_CHOICE;
            particle = group(compositor, particle);
        }

        XSComplexTypeDecl type = new XSComplexTypeDecl();
        type.fContentType = XSComplexTypeDecl.CONTENTTYPE_ELEMENT;
        type.fParticle = particle;
        CMBuilder builder = new CMBuilder(new CMNodeFactory());
        assertNotNull(builder.getContentModel(type, false));

        // A repeated group with multiple children uses the expanded syntax tree.
        XSParticleDecl repeated = group(XSModelGroupImpl.MODELGROUP_SEQUENCE, particle, leaf);
        repeated.fMaxOccurs = 2;
        type.fParticle = repeated;
        assertNotNull(builder.getContentModel(type, false));
    }

    private static XSParticleDecl group(short compositor, XSParticleDecl... children) {
        XSModelGroupImpl model = new XSModelGroupImpl();
        model.fCompositor = compositor;
        model.fParticles = children;
        model.fParticleCount = children.length;
        XSParticleDecl particle = new XSParticleDecl();
        particle.fType = XSParticleDecl.PARTICLE_MODELGROUP;
        particle.fValue = model;
        return particle;
    }

    private static Schema newSchema(String xsd) throws Exception {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        return factory.newSchema(new StreamSource(new StringReader(xsd)));
    }

    private static String nestedModelGroupSchema(String modelGroup, int depth) {
        StringBuilder schema = new StringBuilder();
        schema.append("<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>");
        schema.append("<xs:element name='root'><xs:complexType>");
        for (int i = 0; i < depth; i++) {
            schema.append("<xs:").append(modelGroup).append('>');
        }
        schema.append("<xs:element name='leaf' type='xs:string'/>");
        for (int i = 0; i < depth; i++) {
            schema.append("</xs:").append(modelGroup).append('>');
        }
        schema.append("</xs:complexType></xs:element></xs:schema>");
        return schema.toString();
    }
}
