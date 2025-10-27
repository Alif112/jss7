/*
 * TeleStax, Open Source Cloud Communications  Copyright 2012.
 * and individual contributors
 * by the @authors tag. See the copyright.txt in the distribution for a
 * full listing of individual contributors.
 *
 * This is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation; either version 2.1 of
 * the License, or (at your option) any later version.
 *
 * This software is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this software; if not, write to the Free
 * Software Foundation, Inc., 51 Franklin St, Fifth Floor, Boston, MA
 * 02110-1301 USA, or see the FSF site: http://www.fsf.org.
 */

package org.restcomm.protocols.ss7.map.load;

import java.io.File;
import java.io.InputStream;
import java.util.Properties;

import org. apache. log4j. BasicConfigurator;
import org.apache.log4j.FileAppender;
import org.apache.log4j.Logger;
import org.apache.log4j.PropertyConfigurator;
import org.restcomm.protocols.ss7.indicator.RoutingIndicator;
import org.restcomm.protocols.ss7.m3ua.impl.parameter.ParameterFactoryImpl;
import org.restcomm.protocols.ss7.map.api.MAPDialogListener;
import org.restcomm.protocols.ss7.map.api.service.supplementary.MAPServiceSupplementaryListener;
import org. apache. log4j. Appender;
import org. apache. log4j. RollingFileAppender;
/**
 * @author abhayani
 *
 */
public abstract class TestHarness implements MAPDialogListener, MAPServiceSupplementaryListener {

    private static final Logger logger = Logger.getLogger("map.test");

    protected static final String CREATED_DIALOGS = "CreatedScenario";
    protected static final String SUCCESSFUL_DIALOGS = "CompletedScenario";
    protected static final String ERROR_DIALOGS = "FailedScenario";

    protected static final String LOG_FILE_NAME = "log.file.name";
    protected static String logFileName = "app.log";

    protected static int NDIALOGS = 50000;

    protected static int MAXCONCURRENTDIALOGS = 15;

    // MTP Details
    protected static int CLIENT_SPC = 1;
    protected static int SERVET_SPC = 2;
    protected static int NETWORK_INDICATOR = 2;
    protected static int SERVICE_INIDCATOR = 3; // SCCP
    protected static int SSN = 8;

    // M3UA details
    // protected final String CLIENT_IP = "172.31.96.40";
    protected static String CLIENT_IP = "127.0.0.1";
    protected static int CLIENT_PORT = 2345;

    // protected final String SERVER_IP = "172.31.96.41";
    protected static String SERVER_IP = "127.0.0.1";
    protected static int SERVER_PORT = 3434;

    protected static int ROUTING_CONTEXT = 100;

    protected static int DELIVERY_TRANSFER_MESSAGE_THREAD_COUNT = Runtime.getRuntime().availableProcessors() * 2;

    protected static int RAMP_UP_PERIOD = -100;

    protected final String SERVER_ASSOCIATION_NAME = "serverAsscoiation";
    protected final String CLIENT_ASSOCIATION_NAME = "clientAsscoiation";

    protected final String SERVER_NAME = "testserver";

    // TCAP Details
    protected static final int MAX_DIALOGS = 500000;

    protected static String SCCP_CLIENT_ADDRESS = null;
    protected static String SCCP_SERVER_ADDRESS = null;

    protected static RoutingIndicator ROUTING_INDICATOR = RoutingIndicator.ROUTING_BASED_ON_DPC_AND_SSN;

    protected final ParameterFactoryImpl factory = new ParameterFactoryImpl();

    protected static int TEST_START_DELAY = 20000;
    protected static int TEST_END_DELAY = 3000;
    protected static int PRINT_WRITER_PERIOD = 2000;

    protected TestHarness() {
        init();
    }

    public void init() {
        try {
            // 1) If log4j is already configured (e.g., via -Dlog4j.configuration), do not reconfigure.
            if (org.apache.log4j.LogManager.getRootLogger().getAllAppenders().hasMoreElements()) {
                // Already configured — continue
            } else {
                // 2) Try classpath /log4j.properties; if missing, fall back to BasicConfigurator
                try (InputStream in = TestHarness.class.getResourceAsStream("/log4j.properties")) {
                    if (in != null) {
                        Properties props = new Properties();
                        props.load(in);
                        PropertyConfigurator.configure(props);
                    } else {
                        // Nothing on classpath; minimal console config
                        BasicConfigurator.configure();
                    }
                }
            }

            // 3) Optional runtime override: -Dlog.file.name=/abs/path/app.log
            String lf = System.getProperty(LOG_FILE_NAME); // "log.file.name"
            if (lf != null && !lf.trim().isEmpty()) {
                logFileName = lf.trim();
            }

            // If an override is set, retarget existing File/RollingFile appenders instead of adding new ones.
            if (logFileName != null && !logFileName.isEmpty()) {
                File target = new File(logFileName);
                File parent = target.getAbsoluteFile().getParentFile();
                if (parent != null && !parent.exists()) {
                    // ensure parent dir exists
                    parent.mkdirs();
                }

                // Update appenders on the current logger (and optionally its ancestors)
                @SuppressWarnings("unchecked")
                java.util.Enumeration<Appender> en = logger.getAllAppenders();
                boolean updated = false;
                while (en != null && en.hasMoreElements()) {
                    Appender ap = en.nextElement();
                    if (ap instanceof FileAppender) {
                        FileAppender fa = (FileAppender) ap;
                        fa.setFile(logFileName);
                        fa.setAppend(true);
                        fa.activateOptions(); // apply changes
                        updated = true;
                    }
                }

                // If no file appender exists yet, add exactly one (avoid duplicates)
                if (!updated) {
                    RollingFileAppender rfa = new RollingFileAppender();
                    rfa.setName("FILE");
                    rfa.setFile(logFileName, true, false, 8192);
                    rfa.setMaxBackupIndex(5);
                    rfa.setMaxFileSize("10MB");
                    rfa.setLayout(new org.apache.log4j.PatternLayout("%d %-5p [%t] %c - %m%n"));
                    rfa.activateOptions();
                    logger.addAppender(rfa);
                }
            }

            logger.debug("log4j configured (logger=" + logger.getName() + ", file=" + logFileName + ")");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException(ex);
        }
    }

}
