package com.example

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.round

data class MeatTypePreset(
    val name: String,
    val lossPercent: Int
)

sealed interface CheckStatus {
    data object NothingEntered : CheckStatus
    data object AwaitingCurrentWeight : CheckStatus
    data class InProgress(
        val currentLossFormatted: String,
        val remainingGramsFormatted: String
    ) : CheckStatus

    data class Done(
        val currentLossFormatted: String
    ) : CheckStatus
}

data class MeatCuringUiState(
    val meatTypes: List<MeatTypePreset> = defaultMeatTypes,
    val quickLossPresets: List<Int> = listOf(20, 25, 30, 35, 40),
    val selectedMeatTypeName: String? = null,
    val initialWeightInput: String = "",
    val targetLossInput: String = "30",
    val currentWeightInput: String = "",
    val targetLossLabelValue: String = "30",
    val sliderValue: Float = 30f,
    val targetWeightFormatted: String? = null,
    val evaporationFormatted: String? = null,
    val targetLossFormatted: String? = null,
    val progressFraction: Float = 0f,
    val checkStatus: CheckStatus = CheckStatus.NothingEntered
) {
    fun isMeatTypeSelected(preset: MeatTypePreset): Boolean {
        if (selectedMeatTypeName != preset.name) return false
        val parsed = parseCzechDecimal(targetLossInput) ?: return false
        return parsed == preset.lossPercent.toDouble()
    }

    companion object {
        val defaultMeatTypes = listOf(
            MeatTypePreset("Fuet", 35),
            MeatTypePreset("Pršut", 35),
            MeatTypePreset("Panceta", 30),
            MeatTypePreset("Klobása", 30),
            MeatTypePreset("Coppa", 35)
        )
    }
}

class MeatCuringViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(recalculate(MeatCuringUiState()))
    val uiState: StateFlow<MeatCuringUiState> = _uiState.asStateFlow()

    fun onSelectMeatType(preset: MeatTypePreset) {
        _uiState.update { current ->
            recalculate(
                current.copy(
                    selectedMeatTypeName = preset.name,
                    targetLossInput = preset.lossPercent.toString()
                )
            )
        }
    }

    fun onInitialWeightChanged(value: String) {
        val sanitized = filterDecimalInput(value)
        _uiState.update { current ->
            recalculate(current.copy(initialWeightInput = sanitized))
        }
    }

    fun onTargetLossChanged(value: String) {
        val sanitized = filterDecimalInput(value)
        _uiState.update { current ->
            recalculate(current.copy(targetLossInput = sanitized))
        }
    }

    fun onSliderChanged(value: Float) {
        val roundedPercent = round(value).toInt().coerceIn(5, 60)
        _uiState.update { current ->
            recalculate(current.copy(targetLossInput = roundedPercent.toString()))
        }
    }

    fun onQuickLossSelected(percent: Int) {
        _uiState.update { current ->
            recalculate(current.copy(targetLossInput = percent.toString()))
        }
    }

    fun onCurrentWeightChanged(value: String) {
        val sanitized = filterDecimalInput(value)
        _uiState.update { current ->
            recalculate(current.copy(currentWeightInput = sanitized))
        }
    }

    private fun filterDecimalInput(raw: String): String {
        val normalized = raw.replace(' ', '\u0000').replace("\u0000", "")
        val sb = StringBuilder()
        var hasSeparator = false
        for (ch in normalized) {
            when {
                ch.isDigit() -> sb.append(ch)
                (ch == '.' || ch == ',') && !hasSeparator -> {
                    sb.append(ch)
                    hasSeparator = true
                }
            }
        }
        return sb.toString()
    }

    private fun recalculate(state: MeatCuringUiState): MeatCuringUiState {
        val w0 = parseCzechDecimal(state.initialWeightInput)
        val p = parseCzechDecimal(state.targetLossInput)
        val wn = parseCzechDecimal(state.currentWeightInput)

        val targetLossLabel = if (p == null) "–" else formatCzechNumber(p)
        val sliderVal = if (p != null && p in 5.0..60.0) p.toFloat() else state.sliderValue

        val isPValid = p != null && p >= 0.0 && p < 100.0
        val isW0Valid = w0 != null && w0 > 0.0

        if (!isW0Valid || !isPValid) {
            return state.copy(
                targetLossLabelValue = targetLossLabel,
                sliderValue = sliderVal,
                targetWeightFormatted = null,
                evaporationFormatted = null,
                targetLossFormatted = null,
                progressFraction = 0f,
                checkStatus = CheckStatus.NothingEntered
            )
        }

        val initial = w0!!
        val targetPercent = p!!
        val targetWeight = initial * (1.0 - targetPercent / 100.0)
        val lossGrams = initial - targetWeight

        val targetWeightStr = formatCzechNumber(roundToTenth(targetWeight))
        val evaporationStr = formatCzechNumber(roundToTenth(lossGrams))
        val targetLossStr = formatCzechNumber(targetPercent)

        if (wn == null || wn <= 0.0) {
            return state.copy(
                targetLossLabelValue = targetLossLabel,
                sliderValue = sliderVal,
                targetWeightFormatted = targetWeightStr,
                evaporationFormatted = evaporationStr,
                targetLossFormatted = targetLossStr,
                progressFraction = 0f,
                checkStatus = CheckStatus.AwaitingCurrentWeight
            )
        }

        val currentLoss = (1.0 - wn / initial) * 100.0
        val progress = if (targetPercent > 0.0) {
            (currentLoss / targetPercent).toFloat().coerceIn(0f, 1f)
        } else {
            if (wn <= targetWeight) 1f else 0f
        }

        val status = if (wn <= targetWeight) {
            CheckStatus.Done(
                currentLossFormatted = formatCzechNumber(roundToTenth(currentLoss))
            )
        } else {
            CheckStatus.InProgress(
                currentLossFormatted = formatCzechNumber(roundToTenth(currentLoss)),
                remainingGramsFormatted = formatCzechNumber(roundToTenth(wn - targetWeight))
            )
        }

        return state.copy(
            targetLossLabelValue = targetLossLabel,
            sliderValue = sliderVal,
            targetWeightFormatted = targetWeightStr,
            evaporationFormatted = evaporationStr,
            targetLossFormatted = targetLossStr,
            progressFraction = progress,
            checkStatus = status
        )
    }
}

private fun parseCzechDecimal(input: String): Double? {
    val trimmed = input.trim().replace(',', '.')
    if (trimmed.isEmpty() || trimmed == ".") return null
    val parsed = trimmed.toDoubleOrNull() ?: return null
    return if (parsed.isFinite()) parsed else null
}

private fun roundToTenth(value: Double): Double {
    val rounded = round(value * 10.0) / 10.0
    return if (rounded == -0.0) 0.0 else rounded
}

private val czechLocale: Locale = Locale.forLanguageTag("cs-CZ")

private fun formatCzechNumber(value: Double): String {
    val normalized = if (value == -0.0) 0.0 else value
    val formatter = NumberFormat.getNumberInstance(czechLocale).apply {
        maximumFractionDigits = 1
        minimumFractionDigits = 0
        isGroupingUsed = true
    }
    return formatter.format(normalized)
}
