package com.example

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.LocalMeatCuringColors

@Composable
fun MeatCuringRoute(
    viewModel: MeatCuringViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MeatCuringScreen(
        uiState = uiState,
        onSelectMeatType = viewModel::onSelectMeatType,
        onInitialWeightChanged = viewModel::onInitialWeightChanged,
        onTargetLossChanged = viewModel::onTargetLossChanged,
        onSliderChanged = viewModel::onSliderChanged,
        onQuickLossSelected = viewModel::onQuickLossSelected,
        onCurrentWeightChanged = viewModel::onCurrentWeightChanged,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeatCuringScreen(
    uiState: MeatCuringUiState,
    onSelectMeatType: (MeatTypePreset) -> Unit,
    onInitialWeightChanged: (String) -> Unit,
    onTargetLossChanged: (String) -> Unit,
    onSliderChanged: (Float) -> Unit,
    onQuickLossSelected: (Int) -> Unit,
    onCurrentWeightChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMeatCuringColors.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colors.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_hero_sausage),
                    contentDescription = stringResource(R.string.hero_content_description),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .height(176.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.text,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(R.string.hero_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.muted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Card 1: Meat type, initial weight, target loss
                CuringCard {
                    FieldLabel(text = stringResource(R.string.label_meat_type))

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        uiState.meatTypes.forEach { preset ->
                            val selected = uiState.isMeatTypeSelected(preset)
                            PresetPillChip(
                                label = "${preset.name} · ${preset.lossPercent} %",
                                selected = selected,
                                onClick = { onSelectMeatType(preset) },
                                modifier = Modifier.testTag("meat_type_${preset.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.hint_meat_type),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FieldLabel(text = stringResource(R.string.label_initial_weight))

                    Spacer(modifier = Modifier.height(6.dp))

                    NumberUnitRow(
                        value = uiState.initialWeightInput,
                        onValueChange = onInitialWeightChanged,
                        placeholder = stringResource(R.string.placeholder_initial_weight),
                        unit = stringResource(R.string.unit_grams),
                        imeAction = ImeAction.Next,
                        testTag = "initial_weight_input"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    FieldLabel(
                        text = "${stringResource(R.string.label_target_loss_prefix)} ${uiState.targetLossLabelValue} %"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    val sliderDescription = stringResource(R.string.slider_content_description)
                    Slider(
                        value = uiState.sliderValue,
                        onValueChange = onSliderChanged,
                        valueRange = 5f..60f,
                        steps = 54,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accent,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = colors.line,
                            activeTickColor = Color.Transparent,
                            inactiveTickColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = sliderDescription }
                            .testTag("target_loss_slider")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    NumberUnitRow(
                        value = uiState.targetLossInput,
                        onValueChange = onTargetLossChanged,
                        placeholder = "",
                        unit = stringResource(R.string.unit_percent),
                        imeAction = ImeAction.Next,
                        testTag = "target_loss_input"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        uiState.quickLossPresets.forEach { percent ->
                            PresetPillChip(
                                label = "$percent %",
                                selected = false,
                                onClick = { onQuickLossSelected(percent) },
                                modifier = Modifier.testTag("loss_preset_$percent")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Card 2: Target weight gradient result card
                ResultBannerCard(uiState = uiState)

                Spacer(modifier = Modifier.height(14.dp))

                // Card 3: Current weight check & progress bar
                CuringCard {
                    FieldLabel(text = stringResource(R.string.label_current_weight))

                    Spacer(modifier = Modifier.height(6.dp))

                    NumberUnitRow(
                        value = uiState.currentWeightInput,
                        onValueChange = onCurrentWeightChanged,
                        placeholder = stringResource(R.string.placeholder_current_weight),
                        unit = stringResource(R.string.unit_grams),
                        imeAction = ImeAction.Done,
                        onDone = { focusManager.clearFocus() },
                        testTag = "current_weight_input"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val animatedProgress by animateFloatAsState(
                        targetValue = uiState.progressFraction,
                        animationSpec = tween(durationMillis = 300),
                        label = "curing_progress"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.line)
                            .testTag("progress_bar")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .background(colors.progressFill)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val (statusText, isDone) = when (val status = uiState.checkStatus) {
                        CheckStatus.NothingEntered ->
                            stringResource(R.string.status_nothing_entered) to false

                        CheckStatus.AwaitingCurrentWeight ->
                            stringResource(R.string.status_enter_current_weight) to false

                        is CheckStatus.Done ->
                            stringResource(
                                R.string.status_done_format,
                                status.currentLossFormatted
                            ) to true

                        is CheckStatus.InProgress ->
                            stringResource(
                                R.string.status_progress_format,
                                status.currentLossFormatted,
                                status.remainingGramsFormatted
                            ) to false
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDone) colors.ok else colors.text,
                        modifier = Modifier.testTag("status_text")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = stringResource(R.string.hint_current_weight),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CuringCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = LocalMeatCuringColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.line)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    val colors = LocalMeatCuringColors.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = colors.text
    )
}

@Composable
private fun NumberUnitRow(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    unit: String,
    imeAction: ImeAction,
    testTag: String,
    onDone: () -> Unit = {}
) {
    val colors = LocalMeatCuringColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        color = colors.muted,
                        fontSize = 18.sp
                    )
                }
            } else {
                null
            },
            textStyle = TextStyle(
                color = colors.text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onDone() }
            ),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.background,
                unfocusedContainerColor = colors.background,
                focusedBorderColor = colors.accent,
                unfocusedBorderColor = colors.line,
                cursorColor = colors.accent,
                focusedTextColor = colors.text,
                unfocusedTextColor = colors.text
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag)
        )

        Text(
            text = unit,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted,
            modifier = Modifier.width(24.dp)
        )
    }
}

@Composable
private fun PresetPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMeatCuringColors.current
    val backgroundColor = if (selected) colors.accent else colors.background
    val borderColor = if (selected) colors.accent else colors.line
    val contentColor = if (selected) Color.White else colors.text
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(backgroundColor)
                .border(1.dp, borderColor, RoundedCornerShape(999.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
        }
    }
}

@Composable
private fun ResultBannerCard(
    uiState: MeatCuringUiState,
    modifier: Modifier = Modifier
) {
    val colors = LocalMeatCuringColors.current
    val gradientBrush = Brush.linearGradient(
        colors = listOf(colors.accent, colors.accentGradientEnd),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(gradientBrush)
            .padding(18.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.result_label),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(2.dp))

            val bigText = uiState.targetWeightFormatted?.let {
                "$it ${stringResource(R.string.unit_grams)}"
            } ?: stringResource(R.string.result_placeholder_dash)

            Text(
                text = bigText,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("target_weight_value")
            )

            Spacer(modifier = Modifier.height(2.dp))

            val subText = if (
                uiState.evaporationFormatted != null &&
                uiState.targetLossFormatted != null
            ) {
                stringResource(
                    R.string.result_evaporate_format,
                    uiState.evaporationFormatted,
                    uiState.targetLossFormatted
                )
            } else {
                stringResource(R.string.result_enter_weight)
            }

            Text(
                text = subText,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("evaporation_loss_text")
            )
        }
    }
}
