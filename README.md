# Realtime GPS

Realtime GPS is a small Android app that records live coordinates and opens a map screen for saved positions. It combines GPS updates, Volley requests, and Google Maps markers in a beginner-friendly two-screen flow.

## Screenshots

<img width="1080" height="2400" alt="gps-send" src="https://github.com/user-attachments/assets/c86ed469-db77-436b-b038-ce62c4ae0816" />


## Overview

The app listens for GPS updates, displays latitude and longitude, and sends each position to a PHP endpoint. A second screen loads saved positions from a JSON endpoint and places them on a Google Map.

## Features

- Runtime location permission request
- GPS updates with `LocationManager`
- Volley POST request for saving positions
- Device identifier included with each payload
- Google Maps screen for saved markers
- JSON loading with fallback demo positions
- Cleartext network configuration for emulator backend access

## Tech Stack

- Java
- XML layouts
- AndroidX AppCompat
- Android Location APIs
- Volley
- Google Maps SDK for Android

## App Screens

- **GPS Sender**: shows the latest coordinates and sends them to the PHP service.
- **Map Positions**: displays positions returned by the backend or demo markers when the service is unavailable.

## Project Structure

```text
app/
  src/main/
    java/com/example/lab13/
      MainActivity.java
      MapsActivity.java
    res/
      layout/activity_main.xml
      layout/activity_maps.xml
      xml/network_security_config.xml
docs/
  screenshots/
```

## Implementation

`MainActivity` handles permission checks, GPS updates, and POST requests to `createPosition.php`. `MapsActivity` uses a `SupportMapFragment` and a Volley JSON request to read `showPositions.php`, then adds a marker for each saved coordinate.

## Build

```powershell
.\gradlew.bat assembleDebug
```
