package com.example.ucp2pam_0188.ui.hewan

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.ui.auth.FieldLabel
import com.example.ucp2pam_0188.ui.auth.fieldColors
import com.example.ucp2pam_0188.ui.components.BannerTone
import com.example.ucp2pam_0188.ui.components.FeedbackBanner
import com.example.ucp2pam_0188.ui.theme.TernakKUTheme
import com.example.ucp2pam_0188.ui.theme.TernakShapes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    state: HewanFormUiState,
    onNavigateBack: () -> Unit,
    onRetryLoad: () -> Unit,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onTanggalLahirChange: (String) -> Unit,
    onTanggalLahirPicked: (Long) -> Unit,
    onClearTanggalLahir: () -> Unit,
    onStatusChange: (HewanStatus) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToMillis(state.tanggalLahir)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let(onTanggalLahirPicked)
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    val titleText = if (state.isEditMode) "Edit Hewan" else "Tambah Hewan"
    val submitLabel = if (state.isEditMode) "Simpan Perubahan" else "Simpan Hewan"

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(titleText, style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            enabled = !state.isSubmitting,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        titleContentColor = colors.onBackground
                    )
                )
                HorizontalDivider(color = colors.outlineVariant)
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                when {
                    state.isLoadingInitial -> {
                        Surface(
                            color = colors.surface,
                            shape = TernakShapes.Card,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.5.dp,
                                    color = colors.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Memuat data hewan...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }

                    state.loadError != null -> {
                        Surface(
                            color = colors.surface,
                            shape = TernakShapes.Card,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text(
                                    text = "Gagal memuat data hewan",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = state.loadError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = onRetryLoad,
                                    shape = TernakShapes.Button,
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Coba lagi")
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            text = if (state.isEditMode) {
                                "Perbarui informasi hewan pada katalog."
                            } else {
                                "Catat hewan baru ke dalam katalog peternakan."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            color = colors.surface,
                            shape = TernakShapes.Card,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                FeedbackBanner(
                                    message = state.submitError,
                                    tone = BannerTone.Error,
                                    modifier = Modifier.padding(
                                        bottom = if (state.submitError != null) 16.dp else 0.dp
                                    )
                                )

                                FieldLabel("Nama Hewan")
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = state.nama,
                                    onValueChange = onNamaChange,
                                    placeholder = { Text("Masukkan nama atau kode ternak") },
                                    singleLine = true,
                                    enabled = !state.isSubmitting,
                                    isError = state.namaError != null,
                                    supportingText = state.namaError?.let { err -> { Text(err) } },
                                    shape = TernakShapes.Input,
                                    colors = fieldColors(),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                FieldLabel("Jenis Hewan")
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = state.jenis,
                                    onValueChange = onJenisChange,
                                    placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                                    singleLine = true,
                                    enabled = !state.isSubmitting,
                                    isError = state.jenisError != null,
                                    supportingText = state.jenisError?.let { err -> { Text(err) } },
                                    shape = TernakShapes.Input,
                                    colors = fieldColors(),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Words,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                FieldLabel("Harga (Rp)")
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = state.harga,
                                    onValueChange = onHargaChange,
                                    placeholder = { Text("Angka tanpa titik atau koma") },
                                    prefix = { Text("Rp ") },
                                    singleLine = true,
                                    enabled = !state.isSubmitting,
                                    isError = state.hargaError != null,
                                    supportingText = {
                                        when {
                                            state.hargaError != null -> Text(state.hargaError)
                                            state.hargaPreview != null -> Text("Terbaca: ${state.hargaPreview}")
                                        }
                                    },
                                    shape = TernakShapes.Input,
                                    colors = fieldColors(),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Down) }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                FieldLabel("Tanggal Lahir (Opsional)")
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = state.tanggalLahir,
                                    onValueChange = onTanggalLahirChange,
                                    placeholder = { Text("YYYY-MM-DD") },
                                    singleLine = true,
                                    enabled = !state.isSubmitting,
                                    isError = state.tanggalLahirError != null,
                                    supportingText = state.tanggalLahirError?.let { err -> { Text(err) } }
                                        ?: { Text("Kosongkan jika belum diketahui") },
                                    trailingIcon = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (state.tanggalLahir.isNotEmpty()) {
                                                IconButton(
                                                    onClick = onClearTanggalLahir,
                                                    enabled = !state.isSubmitting
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Close,
                                                        contentDescription = "Kosongkan tanggal lahir"
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = {
                                                    keyboardController?.hide()
                                                    showDatePicker = true
                                                },
                                                enabled = !state.isSubmitting
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.CalendarMonth,
                                                    contentDescription = "Pilih tanggal lahir"
                                                )
                                            }
                                        }
                                    },
                                    shape = TernakShapes.Input,
                                    colors = fieldColors(),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Ascii,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            keyboardController?.hide()
                                            onSubmit()
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                FieldLabel("Status Katalog")
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    StatusChoiceButton(
                                        status = HewanStatus.TERSEDIA,
                                        selected = state.status == HewanStatus.TERSEDIA,
                                        enabled = !state.isSubmitting,
                                        onClick = { onStatusChange(HewanStatus.TERSEDIA) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusChoiceButton(
                                        status = HewanStatus.TERJUAL,
                                        selected = state.status == HewanStatus.TERJUAL,
                                        enabled = !state.isSubmitting,
                                        onClick = { onStatusChange(HewanStatus.TERJUAL) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = {
                                        keyboardController?.hide()
                                        onSubmit()
                                    },
                                    enabled = !state.isSubmitting,
                                    shape = TernakShapes.Button,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    if (state.isSubmitting) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = colors.onPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text("Menyimpan...", style = MaterialTheme.typography.labelLarge)
                                    } else {
                                        Text(submitLabel, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChoiceButton(
    status: HewanStatus,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val (bg, fg, border) = when {
        selected && status == HewanStatus.TERSEDIA -> Triple(
            colors.primaryContainer,
            colors.onPrimaryContainer,
            colors.primary
        )
        selected && status == HewanStatus.TERJUAL -> Triple(
            colors.tertiaryContainer,
            colors.onTertiaryContainer,
            colors.tertiary
        )
        else -> Triple(
            colors.surface,
            colors.onSurfaceVariant,
            colors.outlineVariant
        )
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        color = bg,
        contentColor = fg,
        shape = TernakShapes.Input,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, border),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HewanFormPreview() {
    TernakKUTheme(darkTheme = false) {
        HewanFormScreen(
            state = HewanFormUiState(
                nama = "Limosin A1",
                jenis = "Sapi",
                harga = "24500000",
                tanggalLahir = "2024-05-10"
            ),
            onNavigateBack = {},
            onRetryLoad = {},
            onNamaChange = {},
            onJenisChange = {},
            onHargaChange = {},
            onTanggalLahirChange = {},
            onTanggalLahirPicked = {},
            onClearTanggalLahir = {},
            onStatusChange = {},
            onSubmit = {}
        )
    }
}
