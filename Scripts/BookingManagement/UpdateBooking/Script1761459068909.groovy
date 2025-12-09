import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS

import bookingManagement.BookingManagementCommon as Common
import internal.GlobalVariable

Common common = new Common();

def preconditionId = common.precondition()

def requestBody =
	[
		('firstName'): common.convertExcelValue(firstName),
		('lastName'): common.convertExcelValue(lastName),
		('totalPrice'): common.convertExcelValue(totalPrice),
		('depositPaid'): common.convertExcelValue(depositPaid),
		('checkIn'): common.convertExcelValue(checkIn),
		('checkOut'): common.convertExcelValue(checkOut),
		('additionalNeeds'): common.convertExcelValue(additionalNeeds)
	]

'Select API Object Bases On Test Data'
def requestObj = findTestObject(ObjectRepo, [
	('BASEURL'): GlobalVariable.BASEURL,
	('ENDPOINT'): ENDPOINT + "/" + preconditionId,
	('AUTHEN'): common.getToken(),
	('requestBody') : common.createJson(requestBody)
	])

'Send Request'
ResponseObject response = WS.sendRequest(requestObj)

'Log request response'
KeywordUtil.logInfo(
		('\nURL: ' + GlobalVariable.BASEURL + ENDPOINT)
		+('\nTestcase: ' + TestCase)
		+('\nRequest body: ' + requestObj.getBodyContent().getText())
		+('\nResponse: ' + response.getResponseText())
	)

'Verify Content'
common.verifyStatusCode(Flat.toString(), response, SchemaFile)
if (response.getStatusCode() == 200) {
	common.verifyBookingById(preconditionId, requestBody)
}

'Delete Booking'
common.deleteBookingById(preconditionId)





