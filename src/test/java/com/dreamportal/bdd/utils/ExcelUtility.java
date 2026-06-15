package com.dreamportal.bdd.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class ExcelUtility {

    private final String path;

    public ExcelUtility(String path) {
        this.path = path;
    }

    public int getRowCount(String sheetName) throws IOException {
        try (FileInputStream fi = new FileInputStream(path); XSSFWorkbook workbook = new XSSFWorkbook(fi)) {
            return workbook.getSheet(sheetName).getLastRowNum();
        }
    }

    public int getCellCount(String sheetName, int rowNum) throws IOException {
        try (FileInputStream fi = new FileInputStream(path); XSSFWorkbook workbook = new XSSFWorkbook(fi)) {
            XSSFRow row = workbook.getSheet(sheetName).getRow(rowNum);
            return row.getLastCellNum();
        }
    }

    public String getCellData(String sheetName, int rowNum, int colNum) throws IOException {
        try (FileInputStream fi = new FileInputStream(path); XSSFWorkbook workbook = new XSSFWorkbook(fi)) {
            XSSFSheet sheet = workbook.getSheet(sheetName);
            XSSFRow row = sheet.getRow(rowNum);
            if (row == null) {
                return "";
            }
            XSSFCell cell = row.getCell(colNum);
            return new DataFormatter().formatCellValue(cell);
        }
    }

    public void setCellData(String sheetName, int rowNum, int colNum, String value) throws IOException {
        File file = new File(path);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        if (!file.exists()) {
            try (XSSFWorkbook wb = new XSSFWorkbook(); FileOutputStream out = new FileOutputStream(path)) {
                wb.write(out);
            }
        }

        try (FileInputStream in = new FileInputStream(path); XSSFWorkbook wb = new XSSFWorkbook(in)) {
            if (wb.getSheetIndex(sheetName) == -1) {
                wb.createSheet(sheetName);
            }
            XSSFSheet sheet = wb.getSheet(sheetName);
            if (sheet.getRow(rowNum) == null) {
                sheet.createRow(rowNum);
            }
            sheet.getRow(rowNum).createCell(colNum).setCellValue(value);
            try (FileOutputStream out = new FileOutputStream(path)) {
                wb.write(out);
            }
        }
    }
}
