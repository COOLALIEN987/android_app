# MagicBump Android Prototype

Kotlin + Jetpack Compose Android app (minSdk 29) implementing a touch-to-connect architecture:

- `ForegroundProximityService`: sticky foreground monitoring service.
- `SensorFusionDetector`: accelerometer + gyro + magnetometer bump candidate detector with debounce.
- `UltrasonicHandshakeManager`: ultrasonic chirp emit/listen confirmation and temporary session identity generation.
- `PeerDiscoveryManager`: BLE identity advertisement and Wi-Fi Direct auto-pair initiation.
- `WifiDirectTransferManager`: chunked transfer helpers with checksum support.
- `TransferActivity`: dark glassmorphism-style connection + transfer interface.

## Notes

This is a prototype foundation intended for real-device tuning for DSP thresholds, Wi-Fi Direct peer matching, lockscreen UX behavior, and secure session protocol.
