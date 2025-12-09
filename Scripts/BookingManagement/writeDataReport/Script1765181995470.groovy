
import static com.kms.katalon.core.checkpoint.CheckpointFactory.findCheckpoint

import common.ExcelHelpers

def excel = new ExcelHelpers()
//Thread.sleep(5000)
excel.createTempleteReport("Resources/File/TestSuiteReport.xlsx", "TestSuite Report")
excel.writeDataReportIntoExcel()