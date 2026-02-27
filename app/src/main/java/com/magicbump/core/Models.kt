package com.magicbump.core

data class BumpEvent(
    val timestampMs: Long,
    val accelMagnitude: Float,
    val gyroMagnitude: Float,
    val deltaOrientation: Float,
    val durationMs: Long
)

data class SessionIdentity(
    val sessionId: String,
    val deviceName: String,
    val avatarHash: String,
    val capabilityFlags: Int,
    val expiresAtMs: Long
)

enum class HandshakeResult {
    CONFIRMED,
    FAILED,
    TIMEOUT
}
