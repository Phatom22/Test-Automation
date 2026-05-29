package com.sts.automation.excelhandler;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;



public class ExcelHandler
{
	private XSSFSheet ExcelWSheet;
	private XSSFWorkbook ExcelWBook;
	private static final Object EXCEL_WRITE_LOCK = new Object();
	

	//This method is to set the File path and to open the Excel file, Pass Excel Path and Sheetname as Arguments to this method
	public String[][] tabArray;
	public int columnIndex;
	public int rowIndex;
	public int numCols;
	public int numRows;
	public String globalFilePath;
	public String sheetName;



	public ExcelHandler(String PathToExcel,String Sheet,int col,int row)  throws Exception
	{   

		tabArray = null;
		columnIndex = col;
		rowIndex = row;
		
		DataFormatter dataFormatter = new DataFormatter();
		globalFilePath = PathToExcel;
		sheetName = Sheet;

		try (FileInputStream excelFile = new FileInputStream(PathToExcel)) {
			ExcelWBook = new XSSFWorkbook(excelFile);
		}

		ExcelWSheet = ExcelWBook.getSheet(Sheet);
		if (ExcelWSheet == null) {
			throw new RuntimeException("Sheet not found: " + Sheet + " in file: " + PathToExcel);
		}

		Row header = ExcelWSheet.getRow(rowIndex);
		if (header == null) {
			throw new RuntimeException("Header row not found at index: " + rowIndex + " for sheet: " + Sheet);
		}

		numCols = header.getLastCellNum() > 0 ? header.getLastCellNum() : header.getPhysicalNumberOfCells();
		numRows = ExcelWSheet.getLastRowNum() + 1;

		tabArray = new String[numRows][numCols];

		for (int r = 0; r < numRows; r++) {
			Row currentRow = ExcelWSheet.getRow(r);
			for (int c = 0; c < numCols; c++) {
				if (currentRow == null) {
					tabArray[r][c] = "";
					continue;
				}
				Cell cell = currentRow.getCell(c);
				tabArray[r][c] = (cell == null) ? "" : dataFormatter.formatCellValue(cell);
			}
		}

		System.out.println("Finished to intialise Excel");

	}
	
	public String getCellValueSpecific(int rowIncrement, String colName) {
	    int headerRow = rowIndex; // ensure this points to header row
	    int colIWant = -1;

	    for (int i = 0; i < numCols; i++) {
	        String headerValue = tabArray[headerRow][i] == null ? "" : tabArray[headerRow][i].trim();
	        if (headerValue.equalsIgnoreCase(colName.trim())) {
	            colIWant = i;
	            break;
	        }
	    }

	    if (colIWant == -1) {
	        throw new RuntimeException("Column not found: " + colName);
	    }

	    int rowIWant = headerRow + rowIncrement;
	    Object cell = tabArray[rowIWant][colIWant];
	    String cellValue = (cell == null) ? "" : cell.toString().trim();

//	    System.out.println("Value retrieved from Excel is: " + cellValue +
//	        " for row: " + rowIWant + " and column: " + colName);

	    return cellValue;
	}

		
	public String getCellValue(String rowName, String colName) {
	    int headerRow = rowIndex;      // ensure this is your header row
	    int rowLabelCol = columnIndex; // ensure this is your row name column
	    int colIWant = -1;
	    int rowIWant = -1;

	    String normalizedRowName = rowName.trim().replaceAll("\\s+", " ").toLowerCase();
	    String normalizedColName = colName.trim().replaceAll("\\s+", " ").toLowerCase();

	    // Find column index
	    for (int i = 0; i < numCols; i++) {
	        Object val = tabArray[headerRow][i];
	        String currentColName = (val == null ? "" : val.toString())
	                .trim().replaceAll("\\s+", " ").toLowerCase();
	        if (currentColName.equals(normalizedColName)) {
	            colIWant = i;
	            break;
	        }
	    }

	    if (colIWant == -1) {
	        System.err.println("Column not found: " + colName);
	        return null;
	    }

	    // Find row index
	    for (int i = 0; i < numRows; i++) {
	        Object val = tabArray[i][rowLabelCol];
	        String currentRowName = (val == null ? "" : val.toString())
	                .trim().replaceAll("\\s+", " ").toLowerCase();
	        if (currentRowName.equals(normalizedRowName)) {
	            rowIWant = i;
	            break;
	        }
	    }

	    if (rowIWant == -1) {
	        System.err.println("Row not found: " + rowName);
	        return null;
	    }

	    Object cell = tabArray[rowIWant][colIWant];
	    String cellValue = (cell == null ? "" : cell.toString().trim());

//	    System.out.println("Value retrieved from Excel: [" + cellValue +
//	            "] (Row: " + rowName + ", Column: " + colName + ")");

	    return cellValue.isEmpty() ? "null" : cellValue;
	}

	public void setCellValueSpecific(int rowIncrement, String colName, String value) {
		int headerRow = rowIndex;
		int colIWant = -1;

		for (int i = 0; i < numCols; i++) {
			String headerValue = tabArray[headerRow][i] == null ? "" : tabArray[headerRow][i].trim();
			if (headerValue.equalsIgnoreCase(colName.trim())) {
				colIWant = i;
				break;
			}
		}

		if (colIWant == -1) {
			throw new RuntimeException("Column not found: " + colName);
		}

		int rowIWant = headerRow + rowIncrement;
		if (rowIWant < 0 || rowIWant >= numRows) {
			throw new RuntimeException("Row out of range: " + rowIWant);
		}

		Row row = ExcelWSheet.getRow(rowIWant);
		if (row == null) {
			row = ExcelWSheet.createRow(rowIWant);
		}

		Cell cell = row.getCell(colIWant);
		if (cell == null) {
			cell = row.createCell(colIWant);
		}

		String safeValue = value == null ? "" : value;
		cell.setCellValue(safeValue);
		tabArray[rowIWant][colIWant] = safeValue;

		synchronized (EXCEL_WRITE_LOCK) {
			try (FileOutputStream out = new FileOutputStream(globalFilePath)) {
				ExcelWBook.write(out);
				out.flush();
			} catch (IOException e) {
				throw new RuntimeException("Failed to write Excel value for column: " + colName, e);
			}
		}
	}

	private int findColumnIndex(String colName) {
		if (colName == null) {
			return -1;
		}
		for (int i = 0; i < numCols; i++) {
			String headerValue = tabArray[rowIndex][i] == null ? "" : tabArray[rowIndex][i].trim();
			if (headerValue.equalsIgnoreCase(colName.trim())) {
				return i;
			}
		}
		return -1;
	}

	private void ensureTabArrayCapacity(int requiredRows, int requiredCols) {
		int targetRows = Math.max(requiredRows, numRows);
		int targetCols = Math.max(requiredCols, numCols);

		if (tabArray != null && tabArray.length >= targetRows && tabArray[0].length >= targetCols) {
			return;
		}

		String[][] resized = new String[targetRows][targetCols];
		if (tabArray != null) {
			for (int r = 0; r < tabArray.length; r++) {
				for (int c = 0; c < tabArray[r].length; c++) {
					resized[r][c] = tabArray[r][c] == null ? "" : tabArray[r][c];
				}
			}
		}
		for (String[] row : resized) {
			for (int c = 0; c < row.length; c++) {
				if (row[c] == null) {
					row[c] = "";
				}
			}
		}
		tabArray = resized;
		numRows = targetRows;
		numCols = targetCols;
	}

	/**
	 * Set cell value by row + column name. If the column is missing, it will be created in header row.
	 */
	public void setCellValueSpecificAllowCreateColumn(int rowIncrement, String colName, String value) {
		if (colName == null || colName.trim().isEmpty()) {
			throw new RuntimeException("Column name cannot be empty");
		}

		int headerRow = rowIndex;
		int rowIWant = headerRow + rowIncrement;
		if (rowIWant < 0) {
			throw new RuntimeException("Row out of range: " + rowIWant);
		}

		if (rowIWant >= numRows) {
			numRows = rowIWant + 1;
		}

		int colIWant = findColumnIndex(colName);
		if (colIWant == -1) {
			colIWant = numCols;
			numCols = colIWant + 1;
		}

		ensureTabArrayCapacity(numRows, numCols);

		Row header = ExcelWSheet.getRow(headerRow);
		if (header == null) {
			header = ExcelWSheet.createRow(headerRow);
		}

		Cell headerCell = header.getCell(colIWant);
		if (headerCell == null) {
			headerCell = header.createCell(colIWant);
		}
		headerCell.setCellValue(colName);
		tabArray[headerRow][colIWant] = colName;

		Row row = ExcelWSheet.getRow(rowIWant);
		if (row == null) {
			row = ExcelWSheet.createRow(rowIWant);
		}

		Cell cell = row.getCell(colIWant);
		if (cell == null) {
			cell = row.createCell(colIWant);
		}

		String safeValue = value == null ? "" : value;
		cell.setCellValue(safeValue);
		tabArray[rowIWant][colIWant] = safeValue;

		synchronized (EXCEL_WRITE_LOCK) {
			try (FileOutputStream out = new FileOutputStream(globalFilePath)) {
				ExcelWBook.write(out);
				out.flush();
			} catch (IOException e) {
				throw new RuntimeException("Failed to write Excel value for column: " + colName, e);
			}
		}
	}


}
