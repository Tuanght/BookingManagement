import com.kms.katalon.core.annotation.AfterTestSuite
import com.kms.katalon.core.context.TestSuiteContext



class TL {
	@AfterTestSuite
	def afterTL(TestSuiteContext tsc) {
		println "[INFO] Test Suite kết thúc. Bắt đầu chạy background report..."
		
//		String groovy = "C:\\Groovy\\groovy-5.0.3\\bin\\groovy.bat"
//		String script = "D:\\Wordplace\\Katalon\\TuanNM148_BookingManagement\\Include\\scripts\\groovy\\ExcelHelpers.groovy"
//		String[] cmd = ["cmd", "/c", groovy, script]
//		String cmd = "cmd /c start \"\" \"" + groovy + "\" \"" + script + "\""
//		String cmd = "cmd /c start groovy \"" + script + "\""
		
//		String GROOVY_LIB = "C:\\groovy\\lib\\*"
//		String PROJECT_SCRIPT = "D:\\Wordplace\\Katalon\\TuanNM148_BookingManagement\\Include\\scripts\\groovy"
//		
//		String script = PROJECT_SCRIPT + "\\ExcelHelpers.groovy"
//		
//		String[] cmd = [
//			"java",
////			"-cp", "$GROOVY_LIB;$PROJECT_SCRIPT",
//			"-cp", "groovy $PROJECT_SCRIPT",
//			"org.codehaus.groovy.tools.GroovyStarter",
//			"--main", "groovy.ui.GroovyMain",
//			script
//		]
//		
//		// Chạy nền KHÔNG chờ và KHÔNG bị kill
//		Runtime.getRuntime().exec(cmd)
		
		
		
//		def pb = new ProcessBuilder(
//			"cmd", "/c",
//			"groovy", "Include/scripts/groovy/MyReport.groovy"
//		)
//		
//		pb.directory(new File("D:/Wordplace/Katalon/TuanNM148_BookingManagement"))
//		pb.start()

		Runtime.getRuntime().exec([
			"java",
			"-jar",
			"D:\\Wordplace\\Katalon\\TuanNM148_BookingManagement\\Include\\scripts\\groovy\\common\\Test-1.0-SNAPSHOT.jar"
		] as String[])
		
		println "[INFO] Background report đang chạy trong nền..."
	}
}