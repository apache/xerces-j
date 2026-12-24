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

package org.apache.xerces.impl;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;

import junit.framework.TestCase;

import org.apache.xerces.parsers.SAXParser;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.helpers.DefaultHandler;

public class DTDEntityScannerProgressTest extends TestCase {

    private static final String DOCUMENT = "<!DOCTYPE root SYSTEM \"no-progress.dtd\"><root/>";

    public void testExternalDTDScannerMakesProgress() throws Exception {
        final Exception[] failure = new Exception[1];
        Thread thread = new Thread(new Runnable() {
            public void run() {
                try {
                    SAXParser parser = new SAXParser();
                    parser.setEntityResolver(new EntityResolver() {
                        public InputSource resolveEntity(String publicId, String systemId) {
                            return new InputSource(new NoProgressReader());
                        }
                    });
                    parser.setContentHandler(new DefaultHandler());
                    parser.setErrorHandler(new DefaultHandler());
                    parser.parse(new InputSource(new StringReader(DOCUMENT)));
                }
                catch (Exception e) {
                    failure[0] = e;
                }
            }
        });
        thread.setDaemon(true);
        thread.start();
        thread.join(2000);
        if (thread.isAlive()) {
            fail("DTD scanner did not finish when the reader made no progress");
        }
        if (failure[0] != null) {
            throw failure[0];
        }
    }

    private static final class NoProgressReader extends Reader {
        private static final String PREFIX = " \n";
        private boolean served;

        public int read(char[] ch, int offset, int length) throws IOException {
            if (!served) {
                served = true;
                int count = Math.min(length, PREFIX.length());
                PREFIX.getChars(0, count, ch, offset);
                return count;
            }
            return 0;
        }

        public void close() throws IOException {
        }
    }
}
