import com.kms.katalon.core.annotation.BeforeTestCase
import com.kms.katalon.core.context.TestCaseContext
import com.kms.katalon.core.util.KeywordUtil

class TestListener {
	@BeforeTestCase
	def beforeTestCase(TestCaseContext testCaseContext) {
		def flatValue = testCaseContext.getTestCaseVariables().get("Flat")
		if(flatValue != null && flatValue.toString().trim().equals("Skip")){
			KeywordUtil.logInfo("Skip Test Case" + testCaseContext.testCaseId.toString())
			testCaseContext.skipThisTestCase()
		}
	}
}