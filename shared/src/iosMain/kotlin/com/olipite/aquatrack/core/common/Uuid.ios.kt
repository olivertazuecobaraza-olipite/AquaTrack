package com.olipite.aquatrack.core.common

import platform.Foundation.NSUUID

/** iOS: UUID v4 vía `NSUUID().UUIDString`. */
actual fun randomUuid(): String = NSUUID().UUIDString()
