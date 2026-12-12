// Author: Eyebe Joseph, Kengne Kalu, Camilla Pegue, Donlap Batista (Team 3) | Part: online
package com.team3.eyebejoseph_kengnekalu_camillapegue_donlapbatista;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Properties;

/**
 * Decides which database file to use (requirements 7 and 10).
 *  - If warehouse.properties has shared.db.path and that folder is reachable -> ONLINE (shared database,
 *    for example a shared network folder, so many computers use the same data).
 *  - If it is configured but NOT reachable -> OFFLINE: the app keeps working on a local file.
 *  - If nothing is configured -> LOCAL: one computer, one file.
 */
public class ConnectionManager {
    public static final String LOCAL_FILE = "warehouse_local.db";
    private static final String CONFIG = "warehouse.properties";

    private String dbPath = LOCAL_FILE;
    private String mode = "LOCAL";

    public void resolve() {
        createDefaultConfigIfMissing();
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(CONFIG)) {
            props.load(in);
        } catch (IOException e) {
            // no config readable: stay local
        }
        String shared = props.getProperty("shared.db.path", "").trim();
        if (shared.isEmpty()) {
            dbPath = LOCAL_FILE;
            mode = "LOCAL";
        } else if (isReachable(shared)) {
            dbPath = shared;
            mode = "ONLINE";
        } else {
            dbPath = LOCAL_FILE;
            mode = "OFFLINE";
        }
    }

    private boolean isReachable(String path) {
        File parent = new File(path).getAbsoluteFile().getParentFile();
        return parent != null && parent.exists() && parent.canWrite();
    }

    private void createDefaultConfigIfMissing() {
        File f = new File(CONFIG);
        if (f.exists()) {
            return;
        }
        try (FileWriter w = new FileWriter(f)) {
            w.write("# Warehouse settings\n");
            w.write("# To share ONE database between several computers, put the .db file in a shared folder\n");
            w.write("# and write its path below, for example:  shared.db.path=\\\\\\\\PC-NAME\\\\share\\\\warehouse.db\n");
            w.write("# Leave empty to use a local database on this computer.\n");
            w.write("shared.db.path=\n");
        } catch (IOException e) {
            // not critical
        }
    }

    public String getDbPath() { return dbPath; }
    public String getMode() { return mode; }
    public boolean isOnline() { return "ONLINE".equals(mode); }

    public String getLabel() {
        switch (mode) {
            case "ONLINE": return "ONLINE - shared database";
            case "OFFLINE": return "OFFLINE - shared database unreachable, using local copy";
            default: return "LOCAL database";
        }
    }
}
