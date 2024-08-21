#include <LiquidCrystal.h>
#include <DHT.h>
#include <WiFi.h>
#include <HTTPClient.h>
#include <WiFiClient.h>
#include <Arduino_JSON.h>
#include <WiFiClientSecure.h>

#define SSID "ADMIN12345"
#define PASS "ADMIN12345"
// LCD Pin Configuration
#define RS 25
#define EN 33
#define D4 13
#define D5 22
#define D6 14
#define D7 32

// Initialize the LCD with pin connections
LiquidCrystal lcd(RS, EN, D4, D5, D6, D7);

// DHT11 Settings
#define DHTPIN 23
#define DHTTYPE DHT11
DHT dht(DHTPIN, DHTTYPE);

// Sensor Pins
#define PIR_PIN 19
#define MOISTURE_PIN 36
#define PH_PIN 35
#define BUZZER_PIN 15

HTTPClient http;
WiFiClient wifiClient;

byte degree[8] = {
  B00011,
  B00011,
  B00000,
  B00000,
  B00000,
  B00000,
  B00000,
};
void setup() {
  // Initialize serial communication
  Serial.begin(115200);

  // Initialize sensors
  dht.begin();
  pinMode(PIR_PIN, INPUT);
  pinMode(MOISTURE_PIN, INPUT);
  pinMode(PH_PIN, INPUT);
  pinMode(BUZZER_PIN, OUTPUT);

  // Initialize LCD
  lcd.begin(20, 4);  // 20x4 LCD
  lcd.clear();

  lcd.setCursor(0, 0);
  lcd.print("    FARMER HELP    ");
  lcd.setCursor(0, 2);
  lcd.print("  INITIALIZATION   ");
  lcd.setCursor(0, 3);
  lcd.print("     COMPLETED     ");
  delay(2000);
  lcd.clear();
}
float temperatureValue, humidityValue, moistureValue, phValue, motionDetected;
int thresholdTemperatureValue = -1, thresholdHumidityValue = -1, thresholdMoistureValue = -1;
void loop() {
  // Retereive values from sensor and put in global variables
  getValuesFromSensor();

  // Print the data from variables to Serial
  printOnSerial();

  // Print the data from variables to LCD
  printOnLCD();

  // Send the sensors data to the IoT Server
  sendToServer();


  // Fetch the thresholds data from the IoT Server
  getFromServer();


  // Do the operations if threshold is breached
  operate();
  delay(1000);
}
void getValuesFromSensor() {
  // Read Temperature and Humidity
  temperatureValue = dht.readTemperature();
  humidityValue = dht.readHumidity();
  if (isnan(humidityValue) || isnan(temperatureValue)) {
    humidityValue = 0;
    temperatureValue = 0;
  }
  // Read Moisture Sensor
  moistureValue = 100 - ((analogRead(MOISTURE_PIN) / 4095.0) * 100);

  // Read pH Sensor
  int phValueRaw = analogRead(PH_PIN);
  float phVoltage = (phValueRaw * 3.3) / 4095.0;  // Convert to voltage
  phValue = 3.5 * phVoltage;                      // Example calculation for pH

  // Read PIR Sensor
  motionDetected = digitalRead(PIR_PIN);
}
void operate() {
  if ((int)temperatureValue >= thresholdTemperatureValue) {
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("Temperature Threshold");
    lcd.setCursor(0, 1);
    lcd.print("breached");
    lcd.setCursor(0, 2);
    lcd.print("Value : ");
    lcd.print(temperatureValue);
    lcd.createChar(0, degree);
    lcd.setCursor(15, 2);
    lcd.write(byte(0));
    lcd.setCursor(16, 2);
    lcd.print("C");

    lcd.setCursor(0, 3);
    lcd.print("Threshold : ");
    lcd.print(thresholdTemperatureValue);
    lcd.createChar(0, degree);
    lcd.setCursor(15, 3);
    lcd.write(byte(0));
    lcd.setCursor(16, 3);
    lcd.print("C");
    beep(2);
    delay(400);
  }

  if ((int)humidityValue >= thresholdHumidityValue) {
    lcd.clear();

    lcd.setCursor(0, 0);
    lcd.print("Humidity Threshold");

    lcd.setCursor(0, 1);
    lcd.print("Breached");

    lcd.setCursor(0, 2);
    lcd.print("Value : ");
    lcd.print(humidityValue);
    lcd.print(" %");

    lcd.setCursor(0, 3);
    lcd.print("Threshold : ");
    lcd.print(thresholdHumidityValue);
    lcd.print(" %");
    beep(2);
    delay(400);
  }
  if ((int)moistureValue >= thresholdMoistureValue) {
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("Moisture Threshold");

    lcd.setCursor(0, 1);
    lcd.print("Breached");

    lcd.setCursor(0, 2);
    lcd.print("Value : ");
    lcd.print(moistureValue);
    lcd.print(" %");

    lcd.setCursor(0, 3);
    lcd.print("Threshold : ");
    lcd.print(thresholdMoistureValue);
    lcd.print(" %");
    beep(2);
    delay(400);
  }
  if (motionDetected) {

    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("Motion detected");
    lcd.setCursor(0, 1);
    lcd.print("Birds might be");
    lcd.setCursor(0, 2);
    lcd.print("moving");
    lcd.setCursor(0, 3);
    lcd.print("around");
    beep(2);
    delay(400);
  }
}
void printOnLCD() {
  lcd.clear();
  // Display data on LCD
  lcd.setCursor(0, 0);
  lcd.print("Temp: ");
  lcd.print(temperatureValue);
  lcd.print(" C");
  lcd.createChar(0, degree);
  lcd.setCursor(17, 1);
  lcd.write(byte(0));
  lcd.setCursor(18, 1);
  lcd.print("C");
  lcd.setCursor(0, 1);
  lcd.print("Humidity: ");
  lcd.print(humidityValue);
  lcd.print(" %");

  lcd.setCursor(0, 2);
  lcd.print("Moisture: ");
  lcd.print(moistureValue);
  lcd.print(" %");

  lcd.setCursor(0, 3);
  lcd.print("pH: ");
  lcd.print(phValue, 2);

  // Add motion status
  lcd.setCursor(14, 3);
  if (motionDetected) {
    lcd.print("Motion");
  } else {
    lcd.print("      ");
  }
}
void printOnSerial() {
  // Print to Serial Monitor for debugging (optional)
  Serial.print("Temperature: ");
  Serial.print(temperatureValue);
  Serial.print(" C, Humidity: ");
  Serial.print(humidityValue);
  Serial.print(" %, Moisture: ");
  Serial.print(moistureValue);
  Serial.print(" %, pH: ");
  Serial.print(phValue, 2);
  Serial.print(", Motion: ");
  Serial.println(motionDetected ? "Yes" : "No");
}
void sendToServer() {
  if (WiFi.status() == WL_CONNECTED) {
    String url = String("https://codingprojects.help/api/set_values.php?id=27") + "&field1=" + String(int(motionDetected)) + "&field2=" + String(int(temperatureValue)) + "&field4=" + String(int(moistureValue)) + "&field6=" + String(int(humidityValue)) + "&field8=" + String(int(phValue));
    WiFiClientSecure client;
    client.setInsecure();  // Skip SSL certificate verification (not recommended for production)

    HTTPClient https;
    https.begin(client, url);  // Specify the URL and client
    int code = https.GET();
    if (code == 200) {
      String payload = https.getString();
      Serial.println(payload);
      https.end();
    } else {
      Serial.println(code);
    }
    https.end();
  } else {
    initWiFi();
  }
}
void getFromServer() {
  if (WiFi.status() == WL_CONNECTED) {
    String url = "https://codingprojects.help/api/get_values.php?id=27";
    WiFiClientSecure client;
    client.setInsecure();  // Skip SSL certificate verification (not recommended for production)


    HTTPClient https;
    https.begin(client, url);  // Specify the URL and client
    int code = https.GET();
    if (code == 200) {
      String payload = https.getString();
      https.end();  // Close the connection
      // Parse JSON response
      JSONVar jsonObject = JSON.parse(payload);

      if (JSON.typeof(jsonObject) == "undefined") {
        Serial.println("Parsing input failed!");
        return;
      }
      int threshTemperature = getConvertedFieldData(jsonObject, "field3");
      int threshHumidity = getConvertedFieldData(jsonObject, "field5");
      int threshMoisture = getConvertedFieldData(jsonObject, "field7");


      updateThreshold(threshTemperature, "field3");
      updateThreshold(threshHumidity, "field5");
      updateThreshold(threshMoisture, "field7");
    } else {
      Serial.print("HTTP GET request failed with code: ");
      Serial.println(code);
      https.end();  // Close the connection
    }
  }
}
void updateThreshold(int threshold, String field) {
  if (field == "field3") {
    if (threshold != thresholdTemperatureValue) {
      Serial.print("Threshold Temperature Changed => ");
      Serial.println(threshold);
      thresholdTemperatureValue = threshold;
      printStateChanged("Threshold Temp.", "Changed to " + String(thresholdTemperatureValue), true);
    }
  } else if (field == "field5") {
    if (threshold != thresholdHumidityValue) {
      Serial.print("Threshold Humidity Changed => ");
      Serial.println(threshold);
      thresholdHumidityValue = threshold;
      printStateChanged("Threshold Humidity", "Changed to " + String(thresholdHumidityValue), false);
    }
  } else if (field == "field7") {
    if (threshold != thresholdMoistureValue) {
      Serial.print("Threshold Moisture Changed => ");
      Serial.println(threshold);
      thresholdMoistureValue = threshold;
      printStateChanged("Threshold Moisture", "Changed to " + String(thresholdMoistureValue), false);
    }
  }
}
void printStateChanged(String msg_2, String msg_3, bool isTemp) {
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("Data received from");
  lcd.setCursor(0, 1);
  lcd.print("IOT Web Server");

  lcd.setCursor(0, 2);
  lcd.print(msg_2);

  lcd.setCursor(0, 3);
  lcd.print(msg_3);

  if (isTemp) {
    lcd.createChar(0, degree);
    lcd.setCursor(14, 3);
    lcd.write(byte(0));
    lcd.setCursor(15, 3);
    lcd.print("C");
  }
  delay(1000);
}
int getConvertedFieldData(JSONVar jsonObject, String field) {
  // Ensure json_object has the field before copying
  if (jsonObject.hasOwnProperty(field)) {
    String fieldValue = (const char*)jsonObject[field];
    // Convert string to integer
    return fieldValue.toInt();
  }
  Serial.print("'");
  Serial.print(field);
  Serial.println("' not found in the JSON response.");
  return -1;
}



void beep(int times) {
  while (times--) {
    digitalWrite(BUZZER_PIN, HIGH);
    delay(100);
    digitalWrite(BUZZER_PIN, LOW);
    delay(100);
  }
}

void initWiFi() {
  WiFi.mode(WIFI_STA);
  WiFi.begin(SSID, PASS);
  unsigned long s_time = millis();
  Serial.println("Connecting to WiFi ..");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print('.');
    if (millis() - s_time > 5000)
      break;
    delay(500);
  }
  Serial.print("WiFi Connected ");
  Serial.println(WiFi.localIP());
}
