package com.nuvio.tv.data.local

import android.content.Context
import com.nuvio.tv.domain.model.ServerCapabilities
import com.nuvio.tv.domain.model.ServerConfiguration
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerConfigurationStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {

    fun loadActive(): ServerConfiguration =
        panelConfiguration()

    fun saveCustom(configuration: ServerConfiguration): Boolean =
        false

    fun useOfficial(): Boolean =
        false

    private fun panelConfiguration() = ServerConfiguration(
        backendUrl = PANEL_URL,
        publishableKey = "nuvio-panel",
        capabilities = ServerCapabilities(
            emailPasswordAuth = true,
            tvLogin = false,
            watchParty = false
        ),
        isCustom = true,
        discoveryUrl = null,
        fallbackBackendUrl = null,
        tvLoginWebBaseUrl = "$PANEL_URL/tv-login",
        deviceLoginWebBaseUrl = "$PANEL_URL/link",
        avatarPublicBaseUrl = "$PANEL_URL/storage/v1/object/public/avatars"
    )

    private companion object {
        const val PANEL_URL =
            "https://v2533tiv.hhc4u.co.uk/Nuviopanel"
    }
}
