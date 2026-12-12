package com.nuvio.tv.data.local

import android.content.Context
import com.nuvio.tv.BuildConfig
import com.nuvio.tv.domain.model.ServerCapabilities
import com.nuvio.tv.domain.model.ServerConfiguration
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerConfigurationStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun loadActive(): ServerConfiguration = ServerConfiguration(
        backendUrl = "https://v2533tiv.hhc4u.co.uk/Nuviopanel",
        publishableKey = "nuvio-panel-public",
        capabilities = ServerCapabilities(emailPasswordAuth = true, tvLogin = false, watchParty = false),
        isCustom = true
    )
    fun saveCustom(configuration: ServerConfiguration): Boolean = false
    fun useOfficial(): Boolean = false
}
