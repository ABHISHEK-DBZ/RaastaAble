package com.raastaable.app.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.raastaable.core.ai.BarrierDetectionEngine
import com.raastaable.core.ai.BarrierDetectionResult
import com.raastaable.core.ai.DetectionOutcome
import com.raastaable.core.ai.ModelInfoSnapshot
import com.raastaable.core.ai.ModelRuntimeState
import com.raastaable.core.common.ClockProvider
import com.raastaable.core.common.IdGenerator
import com.raastaable.core.domain.model.ModelMetadata
import com.raastaable.core.domain.repository.ModelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScannerUiState(
    val modelState: ModelRuntimeState = ModelRuntimeState.Uninitialized,
    val modelInfo: ModelInfoSnapshot? = null,
    val lastOutcome: DetectionOutcome? = null,
    val lastDetections: List<BarrierDetectionResult> = emptyList(),
    val isAnalyzing: Boolean = false,
    val activeFilterLabel: String? = null
)

@HiltViewModel
class ScannerViewModel @Inject constructor(
    private val detectionEngine: BarrierDetectionEngine,
    private val modelRepository: ModelRepository,
    private val clock: ClockProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    init {
        initializeEngine()
    }

    fun initializeEngine() {
        viewModelScope.launch {
            val state = detectionEngine.initialize()
            val info = detectionEngine.getModelInfo()
            _uiState.value = _uiState.value.copy(
                modelState = state,
                modelInfo = info
            )
            modelRepository.saveModelMetadata(
                ModelMetadata(
                    id = IdGenerator.newUuid(),
                    version = info.version,
                    fileName = info.modelFileName,
                    sha256Checksum = info.sha256Checksum,
                    isInstalled = state is ModelRuntimeState.Ready,
                    isReady = state is ModelRuntimeState.Ready,
                    delegateUsed = (state as? ModelRuntimeState.Ready)?.delegateUsed ?: "CPU Fallback Ready",
                    labelsCount = info.labels.size,
                    installedAtUtc = clock.nowUtcMillis()
                )
            )
        }
    }

    fun setFilter(label: String?) {
        _uiState.value = _uiState.value.copy(activeFilterLabel = label)
    }

    fun analyzeFrame(bitmap: Bitmap, onResultsReady: () -> Unit = {}) {
        if (_uiState.value.isAnalyzing) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAnalyzing = true)
            val outcome = detectionEngine.detect(bitmap)
            val detections = (outcome as? DetectionOutcome.Success)?.detections.orEmpty()
            _uiState.value = _uiState.value.copy(
                lastOutcome = outcome,
                lastDetections = detections,
                isAnalyzing = false
            )
            if (outcome is DetectionOutcome.Success && detections.isNotEmpty()) {
                onResultsReady()
            }
        }
    }

    override fun onCleared() {
        detectionEngine.close()
        super.onCleared()
    }
}
