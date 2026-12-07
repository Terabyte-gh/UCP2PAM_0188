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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ucp2pam_0188.data.model.HewanDto
import com.example.ucp2pam_0188.ui.components.BannerTone
import com.example.ucp2pam_0188.ui.components.FeedbackBanner
import com.example.ucp2pam_0188.ui.components.StatusStamp
import com.example.ucp2pam_0188.ui.theme.TernakKUTheme
import com.example.ucp2pam_0188.ui.theme.TernakShapes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    state: HewanDetailUiState,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleteConfirm: () -> Unit,
    onRetry: () -> Unit,
    onDismissNotice: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.noticeMessage) {
        if (!state.noticeMessage.isNullOrBlank()) {
            delay(3_500L)
            onDismissNotice()
        }
    }

    val hewan = state.hewan
    if (showDeleteDialog && hewan != null) {
        AlertDialog(
            onDismissRequest = { if (!state.isDeleting) showDeleteDialog = false },
            containerColor = colors.surface,
            title = { Text("Hapus ${hewan.nama}?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Data hewan ini akan dihapus permanen dari katalog dan tidak bisa dikembalikan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm()
                    },
                    shape = TernakShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Detail Hewan", style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = {
                        IconButton(
                            onClick = onNavigateBack,
                            enabled = !state.isDeleting,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Kembali ke katalog"
                            )
                        }
                    },
                    actions = {
                        if (hewan != null) {
                            IconButton(
                                onClick = { onEditClick(hewan.id) },
                                enabled = !state.isDeleting,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit data hewan"
                                )
                            }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                when {
                    state.isLoading -> {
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
                                    text = "Memuat detail hewan...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }

                    hewan == null -> {
                        Surface(
                            color = colors.surface,
                            shape = TernakShapes.Card,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text(
                                    text = "Data tidak dapat dimuat",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = state.errorMessage ?: "Hewan tidak ditemukan.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                OutlinedButton(
                                    onClick = onRetry,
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
                        FeedbackBanner(
                            message = state.noticeMessage,
                            tone = BannerTone.Success,
                            modifier = Modifier.padding(
                                bottom = if (state.noticeMessage != null) 14.dp else 0.dp
                            )
                        )
                        FeedbackBanner(
                            message = state.actionError,
                            tone = BannerTone.Error,
                            modifier = Modifier.padding(
                                bottom = if (state.actionError != null) 14.dp else 0.dp
                            )
                        )

                        StatusStamp(status = hewan.statusEnum)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = hewan.nama,
                            style = MaterialTheme.typography.displaySmall,
                            color = colors.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = hewan.jenis,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Surface(
                            color = colors.primaryContainer.copy(alpha = 0.55f),
                            shape = TernakShapes.Card,
                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "Harga Tercatat",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatRupiah(hewan.harga),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            color = colors.surface,
                            shape = TernakShapes.Card,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)) {
                                DetailRow(label = "ID Katalog", value = "#${hewan.id}")
                                HorizontalDivider(color = colors.outlineVariant)
                                DetailRow(label = "Jenis Hewan", value = hewan.jenis)
                                HorizontalDivider(color = colors.outlineVariant)
                                DetailRow(
                                    label = "Tanggal Lahir",
                                    value = formatTanggalIndo(hewan.tanggalLahir)
                                )
                                HorizontalDivider(color = colors.outlineVariant)
                                DetailRow(label = "Status", value = hewan.statusEnum.label)
                                if (!hewan.createdAt.isNullOrBlank()) {
                                    HorizontalDivider(color = colors.outlineVariant)
                                    DetailRow(
                                        label = "Dicatat",
                                        value = formatTanggalIndo(hewan.createdAt)
                                    )
                                }
                                if (!hewan.updatedAt.isNullOrBlank()) {
                                    HorizontalDivider(color = colors.outlineVariant)
                                    DetailRow(
                                        label = "Diperbarui",
                                        value = formatTanggalIndo(hewan.updatedAt)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { onEditClick(hewan.id) },
                            enabled = !state.isDeleting,
                            shape = TernakShapes.Button,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Edit Data Hewan", style = MaterialTheme.typography.labelLarge)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            enabled = !state.isDeleting,
                            shape = TernakShapes.Button,
                            border = BorderStroke(1.dp, colors.error.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            if (state.isDeleting) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = colors.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Menghapus...", style = MaterialTheme.typography.labelLarge)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Hapus Hewan", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    val colors = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HewanDetailPreview() {
    TernakKUTheme(darkTheme = false) {
        HewanDetailScreen(
            state = HewanDetailUiState(
                isLoading = false,
                hewan = HewanDto(
                    id = 7,
                    nama = "Limosin A1",
                    jenis = "Sapi",
                    tanggalLahir = "2024-05-10",
                    harga = 24500000,
                    status = "tersedia",
                    createdAt = "2026-12-01T08:00:00Z"
                )
            ),
            onNavigateBack = {},
            onEditClick = {},
            onDeleteConfirm = {},
            onRetry = {}
        )
    }
}
