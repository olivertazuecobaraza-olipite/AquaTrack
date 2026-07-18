package com.olipite.aquatrack.core.common

import java.util.UUID

/** Android: UUID v4 vía `java.util.UUID.randomUUID()`. */
actual fun randomUuid(): String = UUID.randomUUID().toString()
