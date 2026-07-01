import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject
import com.kms.katalon.core.mobile.keyword.MobileBuiltInKeywords as Mobile

Mobile.delay(2)

Mobile.startApplication('/Users/amatosya/Katalon Studio/demoMobile/Apps/SauceDemoAndroid.apk', false)

Mobile.delay(5)

Mobile.tap(findTestObject('Object Repository/mobile/Login/grabacion/android.widget.ImageView'), 10)

Mobile.tap(findTestObject('Object Repository/mobile/Login/grabacion/android.widget.TextView - Log In'), 10)

Mobile.tap(findTestObject('Object Repository/mobile/Login/grabacion/android.widget.EditText'), 10)
Mobile.setText(findTestObject('Object Repository/mobile/Login/grabacion/android.widget.EditText'), 'bod@example.com', 10)

Mobile.tap(findTestObject('Object Repository/mobile/Login/grabacion/android.widget.EditText (1)'), 10)
Mobile.setText(findTestObject('Object Repository/mobile/Login/grabacion/android.widget.EditText (1)'), '10203040', 10)

Mobile.tap(findTestObject('Object Repository/mobile/Login/grabacion/android.widget.Button - Login'), 10)

Mobile.delay(2)

Mobile.closeApplication()