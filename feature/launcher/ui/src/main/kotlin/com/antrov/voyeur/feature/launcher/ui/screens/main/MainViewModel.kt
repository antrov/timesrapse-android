package com.antrov.voyeur.feature.launcher.ui.screens.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrov.voyeur.feature.launcher.domain.usecase.GetInstalledAppsUseCase
import com.antrov.voyeur.feature.launcher.domain.usecase.LaunchAppUseCase
import com.antrov.voyeur.feature.launcher.domain.model.ApplicationInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase,
    private val launchAppUseCase: LaunchAppUseCase,
) : ViewModel() {
    private val _applications = MutableStateFlow<List<ApplicationInfo>>(emptyList())
    val applications: StateFlow<List<ApplicationInfo>> = _applications.asStateFlow()

    init {
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            _applications.value = getInstalledAppsUseCase()
        }
    }

    fun launchApp(packageName: String): Boolean =
        launchAppUseCase(packageName)
}