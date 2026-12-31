package com.nuvio.app.features.player

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter

internal actual fun formatLocalPauseClock(): String =
    NSDateFormatter().apply { dateFormat = "h:mm a" }.stringFromDate(NSDate())
