package bookingManagement

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import java.awt.geom.Arc2D.Float
import java.text.SimpleDateFormat;

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS

import common.Common
import common.Constants
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import internal.GlobalVariable

public class BookingManagementCommon extends Common{

	@Keyword
	public createJson(Map<String, Object> _data) {
		def bodyRequest = [
			firstname: _data.firstName,
			lastname: _data.lastName,
			totalprice: _data.totalPrice,
			depositpaid: _data.depositPaid,
			bookingdates: [
				checkin: _data.checkIn,
				checkout: _data.checkOut
			],
			additionalneeds: _data.additionalNeeds
		]

		return super.createUtf8Json(bodyRequest)
	}

	@Keyword
	def String getToken() {

		def requestBody =
				[
					('username'): "admin",
					('password'): "password123",
				]


		RequestObject requestObj = findTestObject("BoM/BoM", [
			('BASEURL'): GlobalVariable.BASEURL,
			('ENDPOINT'): "/auth",
			('requestBody') : JsonOutput.toJson(requestBody)
		])
		requestObj.setRestRequestMethod("POST")

		def response = WS.sendRequest(requestObj)

		verifyStatusCode(Constants.OK, response, "")

		def token = WS.getElementPropertyValue(response, "token")

		return token
	}

	//createNewBooking
	@Keyword
	def int precondition() {

		def jsonSlurper = new JsonSlurper()

		def firstName = "Jane"
		def lastName = "Doe"
		def totalPrice = 2500
		def depositPaid = true
		def checkIn = '2025-10-20'
		def checkOut = '2025-10-21'
		def additionalNeeds = "Breakfast"

		def requestBody =
				[
					('firstName'): firstName,
					('lastName'): lastName,
					('totalPrice'): totalPrice,
					('depositPaid'): depositPaid,
					('checkIn'): checkIn,
					('checkOut'): checkOut,
					('additionalNeeds'): additionalNeeds
				]


		RequestObject requestObj = findTestObject('BoM/BoM', [
			('BASEURL'): GlobalVariable.BASEURL,
			('ENDPOINT'): "/booking",
			('requestBody') : createJson(requestBody)
		])
		requestObj.setRestRequestMethod("POST")
		def response = WS.sendRequestAndVerify(requestObj)

		verifyStatusCode(Constants.OK, response, "")

		def jsonResponse = jsonSlurper.parseText(response.getResponseText())
		def bookingId = jsonResponse.bookingid

		verifyBookingById(bookingId, requestBody)

		return bookingId
	}

	@Keyword
	def void findBookingById(int id, String requestType) {
		RequestObject requestObj = findTestObject('BoM/BoM', [
			('BASEURL'): GlobalVariable.BASEURL,
			('ENDPOINT'): "/booking/" + id,
		])
		requestObj.setRestRequestMethod("GET")
		def response = WS.sendRequestAndVerify(requestObj)
		verifyStatusCode(requestType, response, "")
	}

	@Keyword
	def void deleteBookingById(int id) {

		def token = getToken();

		RequestObject requestObj = findTestObject('BoM/BoM', [
			('BASEURL'): GlobalVariable.BASEURL,
			('ENDPOINT'): '/booking/' + id,
			('AUTHEN'): token
		])
		requestObj.setRestRequestMethod("DELETE")

		def response = WS.sendRequest(requestObj)
		verifyStatusCode(Constants.CREATED, response, "")
		findBookingById(id, Constants.NOT_FOUND)
	}

	@Keyword
	def normalizeTotalPrice(Object totalPrice) {
		if (totalPrice == null) {
			return null
		}

		def valueStr = totalPrice.toString().trim()

		try {
			return valueStr.toFloat().intValue()
		} catch (Exception e) {
			return null
		}
	}

	@Keyword
	def normalizeDepositPaid(Object depositPaid) {
		if (depositPaid == null) {
			return null
		}

		if(depositPaid == "" || depositPaid  == 0 || depositPaid == false) {
			return false
		}

		return true
	}

	@Keyword
	def normalizeDate(Object dateObject) {
		if (dateObject == null) {
			return null
		}

		if (dateObject instanceof String) {
			try {
				def sdf = new SimpleDateFormat("yyyy-MM-dd")
				sdf.setLenient(false)

				sdf.parse(dateObject)
				return dateObject
			} catch (Exception e) {
				return "0NaN-aN-aN"
			}
		} else {
			return "1970-01-01"
		}
	}


	@Keyword
	def void verifyBookingById(int id, Map<String, Object> request) {
		RequestObject requestObj = findTestObject('BoM/BoM', [
			('BASEURL'): GlobalVariable.BASEURL,
			('ENDPOINT'): '/booking/' + id,
		])
		requestObj.setRestRequestMethod("GET")

		def response = WS.sendRequest(requestObj)
		verifyStatusCode(Constants.OK, response, "")

		assert WS.verifyElementPropertyValue(response, 'firstname', request.firstName)
		assert WS.verifyElementPropertyValue(response, 'lastname', request.lastName)
				assert WS.verifyElementPropertyValue(response, 'totalprice', normalizeTotalPrice(request.totalPrice))
				assert WS.verifyElementPropertyValue(response, 'depositpaid', normalizeDepositPaid(request.depositPaid))
				assert WS.verifyElementPropertyValue(response, 'bookingdates.checkin', normalizeDate(request.checkIn))
				assert WS.verifyElementPropertyValue(response, 'bookingdates.checkout', normalizeDate(request.checkOut))
//		assert WS.verifyElementPropertyValue(response, 'totalprice', request.totalPrice)
//		assert WS.verifyElementPropertyValue(response, 'depositpaid', request.depositPaid)
//		assert WS.verifyElementPropertyValue(response, 'bookingdates.checkin', request.checkIn)
//		assert WS.verifyElementPropertyValue(response, 'bookingdates.checkout', request.checkOut)
		assert WS.verifyElementPropertyValue(response, 'additionalneeds', request.additionalNeeds)
	}
}

