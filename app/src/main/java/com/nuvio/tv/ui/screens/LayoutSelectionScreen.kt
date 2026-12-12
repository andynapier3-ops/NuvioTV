@file:OptIn(ExperimentalTvMaterial3Api::class)

package com.nuvio.tv.ui.screens

import com.nuvio.tv.ui.theme.NuvioTheme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.nuvio.tv.domain.model.HomeLayout
import com.nuvio.tv.ui.components.ClassicLayoutPreview
import com.nuvio.tv.ui.components.GridLayoutPreview
import com.nuvio.tv.ui.components.ModernLayoutPreview
import com.nuvio.tv.ui.screens.settings.LayoutSettingsEvent
import com.nuvio.tv.ui.screens.settings.LayoutSettingsViewModel
import androidx.compose.ui.res.stringResource
import com.nuvio.tv.R

@Composable
fun LayoutSelectionScreen(viewModel: LayoutSettingsViewModel = hiltViewModel(), onContinue: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedLayout by remember { mutableStateOf(HomeLayout.MODERN) }
    LaunchedEffect(uiState.selectedLayout) { selectedLayout = uiState.selectedLayout }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.layout_selection_welcome), style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(R.string.layout_selection_subtitle))
        for (layout in listOf(HomeLayout.MODERN, HomeLayout.GRID, HomeLayout.CLASSIC)) {
            var focused by remember { mutableStateOf(false) }
            Box(Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.background(if (focused || selectedLayout == layout) NuvioTheme.colors.FocusBackground else NuvioTheme.colors.BackgroundCard, RoundedCornerShape(12.dp)).clickable { selectedLayout = layout }.padding(24.dp)) {
                Text((if (selectedLayout == layout) "✓  " else "") + layout.name, color = NuvioTheme.colors.TextPrimary)
            }
        }
        var focused by remember { mutableStateOf(false) }
        Box(Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused }.background(if (focused) NuvioTheme.colors.FocusBackground else NuvioTheme.colors.Primary, RoundedCornerShape(12.dp)).clickable { viewModel.onEvent(LayoutSettingsEvent.SelectLayout(selectedLayout)); onContinue() }.padding(24.dp), contentAlignment = Alignment.Center) { Text("Continue", color = NuvioTheme.colors.TextPrimary) }
    }
}
