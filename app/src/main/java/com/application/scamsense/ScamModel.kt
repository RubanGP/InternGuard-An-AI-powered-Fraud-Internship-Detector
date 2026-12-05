package com.application.scamsense

import android.content.Context

/** One shared copy of the model for the whole app (it is large, so it is loaded only once). */
object ScamModel {
    @Volatile
    private var instance: ScamClassifier? = null

    fun get(context: Context): ScamClassifier =
        instance ?: synchronized(this) {
            instance ?: ScamClassifier(context.applicationContext).also { instance = it }
        }
}