package com.bil.qralarm.ui.scancode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil.qralarm.data.model.ScanCode
import com.bil.qralarm.data.repository.ScanCodeRepository
import com.bil.qralarm.scanner.ScannedBarcode
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddCodeState(
    val captured: ScannedBarcode? = null,
    val name: String = "",
)

@HiltViewModel
class AddScanCodeViewModel @Inject constructor(
    private val repository: ScanCodeRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AddCodeState())
    val state: StateFlow<AddCodeState> = _state.asStateFlow()

    /** Locks in the first decoded barcode; later detections are ignored. */
    fun onScanned(barcode: ScannedBarcode) {
        if (_state.value.captured != null) return
        _state.update { it.copy(captured = barcode) }
    }

    fun setName(name: String) = _state.update { it.copy(name = name) }

    fun rescan() = _state.update { AddCodeState() }

    fun save(onDone: () -> Unit) {
        val s = _state.value
        val captured = s.captured ?: return
        viewModelScope.launch {
            repository.save(
                ScanCode(
                    name = s.name.ifBlank { "Code" },
                    rawValue = captured.rawValue,
                    format = captured.format,
                ),
            )
            onDone()
        }
    }
}
