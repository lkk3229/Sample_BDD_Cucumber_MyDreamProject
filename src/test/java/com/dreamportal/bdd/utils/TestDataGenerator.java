package com.dreamportal.bdd.utils;

import java.io.File;
import java.io.IOException;

public final class TestDataGenerator {

    public static final String DEFAULT_PATH = "testData" + File.separator + "dreamData.xlsx";
    public static final String SHEET = "Dreams";

    private static final String[][] SEED = {
            { "DreamName", "ExpectedType" },
            { "Flying over mountains", "Good" },
            { "Lost in maze", "Bad" },
            { "Winning lottery", "Good" },
            { "Being late to exam", "Bad" },
            { "Swimming with dolphins", "Good" },
            { "Time travel adventure", "Good" },
            { "Monster chase", "Bad" }
    };

    private TestDataGenerator() {
    }

    public static String ensureDefault() throws IOException {
        File file = new File(DEFAULT_PATH);
        if (file.exists()) {
            return file.getPath();
        }

        ExcelUtility excel = new ExcelUtility(DEFAULT_PATH);
        for (int r = 0; r < SEED.length; r++) {
            for (int c = 0; c < SEED[r].length; c++) {
                excel.setCellData(SHEET, r, c, SEED[r][c]);
            }
        }
        return file.getPath();
    }
}
