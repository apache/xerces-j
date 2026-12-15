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

package schema.substgroup;

import junit.framework.TestCase;

import org.apache.xerces.parsers.DOMParser;
import org.w3c.dom.DOMConfiguration;
import org.w3c.dom.DOMError;
import org.w3c.dom.DOMErrorHandler;
import org.w3c.dom.Document;

/**
 * Regression test for XERCESJ-1279.
 *
 * Full schema checking may consult a substitution group and then later add
 * more members to the same group. This must not cause a ClassCastException
 * during DOM normalization with schema validation.
 */
public class SubstitutionGroupNormalizationTest extends TestCase {

    public void testNormalizeDocumentWithSubstitutionGroup() throws Exception {
        DOMParser parser = new DOMParser();
        parser.parse(getClass().getResource("test.xml").toString());
        Document document = parser.getDocument();

        DOMConfiguration config = document.getDomConfig();
        config.setParameter("error-handler", new DOMErrorHandler() {
            public boolean handleError(DOMError error) {
                throw (RuntimeException) new RuntimeException(String.valueOf(error.getMessage())).initCause((Throwable) error.getRelatedException());
            }
        });
        config.setParameter("validate", Boolean.TRUE);
        config.setParameter("schema-type", "http://www.w3.org/2001/XMLSchema");
        config.setParameter("schema-location", getClass().getResource("base.xsd").toString());

        document.normalizeDocument();
    }

}
