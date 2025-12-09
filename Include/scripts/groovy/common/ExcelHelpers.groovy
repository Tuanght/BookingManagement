package common;

import java.awt.Color

import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DateUtil
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.apache.poi.xssf.usermodel.XSSFWorkbook

import groovy.io.FileType
import groovy.json.JsonSlurper

public class ExcelHelpers {

	private FileInputStream fis;
	private FileOutputStream fileOut;
	private Workbook wb;
	private Sheet sh;
	private Cell cell;
	private Row row;
	private CellStyle cellstyle;
	private Color mycolor;
	private String excelFilePath;
	private Map<String, Integer> columns = new HashMap<>();

//	static void main(String[] args) {
//		def excel = new ExcelHelpers()
//		Thread.sleep(5000)
//		excel.createTempleteReport("Resources/File/TestSuiteReport.xlsx", "TestSuite Report")
//		excel.writeDataReportIntoExcel()
//	}

	public void setExcelFile(String ExcelPath, String SheetName) throws Exception {
		try {
			File f = new File(ExcelPath)

			if (!f.exists()) {
				wb = new XSSFWorkbook()
				sh = wb.createSheet(SheetName)

				FileOutputStream fos = new FileOutputStream(f)
				wb.write(fos)
				fos.close()

				println "File doesn't exist, so created new Excel file!"
			}

			fis = new FileInputStream(f)
			wb = WorkbookFactory.create(fis)
			fis.close()   // <<<<<< MUST CLOSE


			sh = wb.getSheet(SheetName)
			if (sh == null) {
				sh = wb.createSheet(SheetName)
			}

			this.excelFilePath = f.absolutePath   // <<<<<< IMPORTANT

			// Avoid NullPointer – nếu row 0 chưa có thì bỏ qua
			Row headerRow = sh.getRow(0)
			if (headerRow != null) {
				headerRow.each { cell ->
					columns.put(cell.stringCellValue, cell.columnIndex)
				}
			}
		} catch (Exception e) {
			e.printStackTrace()
			throw e
		}
	}


	public String getCellData(int rownum, int colnum) throws Exception {
		try {
			cell = sh.getRow(rownum).getCell(colnum);
			String CellData = null;
			switch (cell.getCellTypeEnum()) {
				case CellType.STRING:
					CellData = cell.getStringCellValue();
					break;
				case CellType.NUMERIC:
					if (DateUtil.isCellDateFormatted(cell)) {
						CellData = String.valueOf(cell.getDateCellValue());
					} else {
						CellData = String.valueOf((long) cell.getNumericCellValue());
					}
					break;
				case CellType.BOOLEAN:
					CellData = Boolean.toString(cell.getBooleanCellValue());
					break;
				case CellType.BLANK:
					CellData = "";
					break;
			}
			return CellData;
		} catch (Exception e) {
			return "";
		}
	}

	// Gọi ra hàm này nè
	public String getCellDataByName(String columnName, int rownum) throws Exception {
		return getCellData(rownum, columns.get(columnName));
	}

	public void setCellData(String text, int rownum, int colnum) throws Exception {

		if (excelFilePath == null) {
			throw new Exception("excelFilePath is null — Did you forget to call setExcelFile() first?")
		}

		try {
			row = sh.getRow(rownum)
			if (row == null) {
				row = sh.createRow(rownum)
			}

			cell = row.getCell(colnum)
			if (cell == null) {
				cell = row.createCell(colnum)
			}

			cell.setCellValue(text)

			fileOut = new FileOutputStream(new File(excelFilePath))
			wb.write(fileOut)
			fileOut.close()
		} catch (Exception e) {
			e.printStackTrace()
			throw e
		}
	}

	public void writeDataReportIntoExcel() {
		// 1. Tìm folder Reports mới nhất
		File reportRoot = new File("Reports")

		List<File> junitFiles = []

		// Duyệt đệ quy tất cả file JUnit_Report.xml
		reportRoot.eachFileRecurse(FileType.FILES) { f ->
			if (f.name == "JUnit_Report.xml") {
				junitFiles << f
			}
		}

		// Lấy file mới nhất theo lastModified
		File latestJUnit = junitFiles.sort { it.lastModified() }.last()

		// ✔ 4. Đọc XML
		def xml = new XmlSlurper().parse(latestJUnit)

		// ✔ 5. Lấy tag <testsuite>
		def suite = xml.testsuite[0]

		// ✔ 6. Parse dữ liệu
		def testsuiteName = suite.@name.toString()
		def total    = suite.@tests.toString().toInteger()
		def failures = suite.@failures.toString().toInteger()
		def errors   = suite.@errors.toString().toInteger()
		def skipped  = suite.@skipped.toString().toInteger()
		def passed = total - failures - errors - skipped

		int failIndex = 0
		String str = ''
		xml.'**'.findAll { it.name() == 'testcase' }.eachWithIndex { tc, idx ->

			def failure = tc.failure
			if (failure && failure.@message.toString()) {

				failIndex = idx + 1  // STT test case fail

				// -------- LẤY TÊN TEST CASE TRONG CDATA JSON --------
				String cdata = tc.properties.property.text().trim()
				def json = new JsonSlurper().parseText(cdata)
				String testCaseName = json.TestCase   // ví dụ: Successfully with all optional fields...

				// -------- LẤY NỘI DUNG LỖI NGẮN --------
				String fullMsg = failure.@message.toString()

				String shortMsg = ""
				def m = fullMsg =~ /(?s)(Expected status code.*?)( at com)/
				if (m.find()) {
					shortMsg = m.group(1)  // lấy đúng đoạn mong muốn
				}

				//		shortMsg = fullMsg.split(" at com")[0]
				str += "${failIndex}.${testCaseName}: ${(shortMsg.isEmpty()) ? fullMsg : shortMsg}\n"
			}
		}

		int rownum = getRowIndexValueEmpty()
		setCellData(testsuiteName, rownum, 0)
		setCellData(total.toString(), rownum, 1)
		setCellData(passed.toString(), rownum, 2)
		setCellData(failures.toString(), rownum, 3)
		setCellData(errors.toString(), rownum, 4)
		setCellData(skipped.toString(), rownum, 5)
		setCellData(str, rownum, 6)
	}

	public int getRowIndexValueEmpty() {
		int i = 1;
		while (true) {
			if(getCellDataByName("API", i).equals('')) {
				break
			}
			i++
		}
		return i
	}

	public void createTempleteReport(String ExcelPath, String SheetName) {
		setExcelFile(ExcelPath, SheetName)
		setCellData("API", 0, 0)
		setCellData("Total Testcase", 0, 1)
		setCellData("Passed", 0, 2)
		setCellData("Failed", 0, 3)
		setCellData("Error", 0, 4)
		setCellData("Skipped", 0, 5)
		setCellData("Note", 0, 6)
	}
}
