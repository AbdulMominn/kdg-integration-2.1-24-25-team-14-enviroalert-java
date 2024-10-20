## Spike: MQ-2

### 1) What problem are we trying to solve?
The goal is to design a system that detects dangerous levels of smoke, gas and CO levels and immediately triggers an alarm to alert nearby individuals. This solution is essential for preventing harm caused by smoke, high CO levels and gas leaks, which may lead to fires, suffocation, explosions, or health hazards.

### 2) Possible solution:
The solution involves using sensors connected to a microcontroller (Arduino) that continuously monitor smoke, gas and CO levels. When the concentration levels cross a predefined safety threshold, the system will sound an alarm (using a buzzer).

### 2.1) Is this solution feasable?
Yes, this solution is feasible. The MQ-2 sensor can detect combustible gasses such as propane, methane, and carbon monoxide. These sensors are inexpensive and widely used in safety systems.

Gas sensors (MQ-2): €5-€30.
A microcontroller (Arduino) costs approximately €20-€30.
Buzzer/Alarm modules cost around €5.
Additional hardware (breadboards, multi-function shield, batteries): €10-€20
Total approximate cost: €40-€85 per unit.

### 2.2) How much effort does this solution need?
- Integrating the Arduino with Java 21 MVC application: 3-4 weeks.
    Developing the web interface for real-time monitoring and data analysis: 2-3 weeks.
- Hardware Setup (Sensors, Alarms):
    Connecting and calibrating the sensors to the Arduino: 2-3 weeks.
- Testing and Fine-Tuning:
Setting safe gas detection thresholds, ensuring alarm reliability, and integrating real-time data monitoring: 2-3 weeks.

Total: 7-10 weeks for full development, integration and testing.

Knowledge requirements:
- Arduino programming (C/C++)
- Circuit building for sensors and alarms
- Java Spring MVC for web application development
- Knowledge of database management (PostgreSQL) for data storage

The team may need to research gas detection thresholds and best practices for real-time monitoring integration.

### 2.3) Complete documentation of this solution
Hardware Needed:
Gas Sensors (MQ-2): Detects combustible gases such as propane, methane, and carbon monoxide.
Microcontroller (Arduino): Will process the data from the sensors, communicate with the web application and control the alarm.
Alarm/Buzzer Module: Will sound the alarm when dangerous gas levels are detected.
Additional Hardware: Breadboards, shield expansion boards, batteries for sensor connectivity

Software Needed:
Arduino IDE: For programming the microcontroller to read sensor data and trigger the alarm.

Technical Steps:
Sensor Integration: Connect the gas sensor to the Arduino and calibrate it to detect dangerous gas levels.
Alarm Setup: Connect the alarm/buzzer to the Arduino and program it to sound when the gas threshold is exceeded.
Testing: Perform thorough testing to ensure the alarm sounds at the correct gas levels without delay.


### 3) Alternative solution...
The MQ-9 sensor serves as an alternative to the MQ-2, providing enhanced sensitivity for both carbon monoxide (CO) and combustible gases such as methane and propane. This sensor can be integrated with the Arduino and Wi-Fi module to send real-time gas level data to the web application for monitoring and alerts.

### 3.1) Is this solution feasable?
Yes, the MQ-9 sensor is a feasible alternative for detecting both CO and combustible gases with improved accuracy. It is widely available, relatively inexpensive, and can be integrated into the current setup with the Arduino and Wi-Fi module.

Hardware Costs:
    Gas Sensor (MQ-9): €10-€25
    Microcontroller (Arduino): €20-€30
    Wi-Fi Module (ESP8266/ESP32): €5-€10
    Buzzer/Alarm Modules: €5
    Additional Hardware (breadboards, shield expansion boards, batteries): €10-€20

Total approximate cost: €50-€90 per unit.

### 3.2) How much effort does this solution need?
The effort required for coding, hardware setup, and integration into the web application is almost the same as for the MQ-2, estimated at 6-10 weeks.

### 3.3) Complete documentation of this solution
The implementation steps for the MQ-9 are identical to the MQ-2, with the following adjustments:

    Sensor Integration: The Arduino code will be modified to read MQ-9 sensor data and set specific thresholds for CO and combustible gases.
    Calibration: Adjust the calibration process tailored to the MQ-9 sensor's specifications for CO and combustible gases.

All other steps (Wi-Fi communication, alarm setup, web application integration, and testing) remain the same as outlined for the MQ-2.