package com.nuvio.app.features.player

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal actual fun formatLocalPauseClock(): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
