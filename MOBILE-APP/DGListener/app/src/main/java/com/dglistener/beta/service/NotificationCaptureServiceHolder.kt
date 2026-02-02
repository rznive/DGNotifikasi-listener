package com.dglistener.beta.service

import com.dglistener.beta.model.NotificationPayload

object NotificationCaptureServiceHolder {
    private var listener: ((NotificationPayload) -> Unit)? = null

    fun setListener(l: (NotificationPayload) -> Unit) {
        listener = l
    }

    fun notify(payload: NotificationPayload) {
        listener?.invoke(payload)
    }
}
