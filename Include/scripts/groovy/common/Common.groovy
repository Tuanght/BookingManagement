package common

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import java.awt.geom.Arc2D.Float
import java.text.SimpleDateFormat;

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS

import graphql.language.ObjectValue
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import internal.GlobalVariable

public class Common {

	@Keyword
	public void verifyStatusCode(String requestType, ResponseObject response, String SchemaFile) {
		switch (requestType) {
			case Constants.UNAUTHORIZED:
				WS.verifyResponseStatusCode(response, 401)
				break
			case Constants.FORBIDDEN:
				WS.verifyResponseStatusCode(response, 403)
				break
			case Constants.NOT_FOUND:
				WS.verifyResponseStatusCode(response, 404)
				break
			case Constants.BAD_REQUEST:
				WS.verifyResponseStatusCode(response, 400)
				break
			case Constants.CREATED:
				WS.verifyResponseStatusCode(response, 201)
				break
			case Constants.SKIP:
				KeywordUtil.logInfo("Skip test case!")
				break
			default:
				WS.verifyResponseStatusCode(response, 200)

				if(SchemaFile != "") {
					WS.validateJsonAgainstSchema(response, SchemaFile)
				}
		}
	}


	//	public isEmpty(String objValue, Object defaultValue, String fieldName = null) {
	//		def resultValue
	//
	//		if (objValue == "" && objValue != "N/A") {
	//			resultValue = objValue
	//		}
	//		else if (objValue == "N/A" || objValue == "REMOVE") {
	//			resultValue = ""
	//		}
	//		else if (objValue == "+84") {
	////			resultValue = replaceMoblieNoFormat(defaultValue)
	//		}
	//		else if (objValue == "NULL") {
	//			resultValue = null
	//		}
	//		else if (objValue == "VN_STRING") {
	//			resultValue = "Ơkìa"
	//		}
	//		else if (objValue == "REQUEST_DATETIME-1") {
	////			resultValue = getIsoTimeStamp(-1)
	//		}
	//		else if (objValue == "REQUEST_DATETIME+1") {
	////			resultValue = getIsoTimeStamp(+1)
	//		}
	//		else if ()
	//	}

	def convertExcelValue(String value) {
		if (value == null) return null

		value = value.trim()

		if (value.startsWith('"')) {
			return value.substring(1, value.length() - 1)
		}

		if (value.equals("N/A")) return ""

		if (value.equals("removed")) return "ABSENT"

		if (value.equalsIgnoreCase("null")) return null

		if (value.isNumber()) {
			if (value.contains(".")) {
				return Double.parseDouble(value)
			} else {
				return Integer.parseInt(value)
			}
		}

		if (value.equals("true")) {
			return true
		} else if (value.equals("false")) {
			return false
		}

		return value
	}

	def convertStringValue(String value, String Flat) {
		if (value == null) return null

		value = value.trim()

		if (Flat.equals(Constants.OK)) {
			return value.toString()
		} else if (Flat.equals(Constants.BAD_REQUEST)){
			if (value.isNumber()) {
				if (value.contains(".")) {
					return value.toBigDecimal()
				} else {
					return value.toInteger()
				}
			}

			if (value.equals("true")) {
				return true
			} else if (value.equals("false")) {
				return false
			}

			if (value.equalsIgnoreCase("null")) return null
		}
	}



	public createUtf8Json(Map data) {
		def cleanedBodyRequest = removeAbsentField(data)
		def builder = new groovy.json.JsonBuilder(cleanedBodyRequest)
		def jsonText = builder.toPrettyString()

		return jsonText
	}

	public removeAbsentField(Map map) {
		map.findAll { key, value ->
			if (value instanceof Map) {
				map[key] = removeAbsentField(value)
			} else if (value instanceof List) {
				map[key] = value.collect { it instanceof Map ? removeAbsentField(it) : it }
				.findAll { it != "ABSENT" && !(it instanceof Map && it.isEmpty()) }
				return true
			} else {
				return value != "ABSENT"
			}
		}
	}
}

