package com.example.ucp2pam_0188.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ucp2pam_0188.data.model.HewanDto
import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.data.model.UserSession
import com.example.ucp2pam_0188.ui.components.BannerTone
import com.example.ucp2pam_0188.ui.components.FeedbackBanner
import com.example.ucp2pam_0188.ui.components.StatusStamp
import com.example.ucp2pam_0188.ui.components.TernakWordmark
import com.example.ucp2pam_0188.ui.components.ThemeToggleButton
import com.example.ucp2pam_0188.ui.hewan.HewanListUiState
import com.example.ucp2pam_0188.ui.hewan.formatRupiah
import com.example.ucp2pam_0188.ui.hewan.formatTanggalIndo
import com.example.ucp2pam_0188.ui.theme.TernakKUTheme
import com.example.ucp2pam_0188.ui.theme.TernakShapes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    session: UserSession,
    state: HewanListUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onStatusFilterChange: (HewanStatus?) -> Unit,
    onResetFilters: () -> Unit,
    onRefresh: () -> Unit,
    onDismissFeedback: () -> Unit,
    onHewanClick: (Int) -> Unit,
    onAddHewanClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val keyboardController = LocalSoftwareKeyboardController.current
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.feedbackMessage) {
        if (!state.feedbackMessage.isNullOrBlank()) {
            delay(3_500L)
            onDismissFeedback()
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = colors.surface,
            title = { Text("Keluar dari akun?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    text = "Token sesi JWT akan dihapus dari perangkat ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    shape = TernakShapes.Button,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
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
                    title = { TernakWordmark(fontSize = 22.sp, showRule = false) },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        titleContentColor = colors.onBackground
                    ),
                    actions = {
                        ThemeToggleButton(
                            isDarkTheme = isDarkTheme,
                            onToggle = onToggleTheme
                        )
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = "Keluar dari akun",
                                tint = colors.onSurfaceVariant
                            )
                        }
                    }
                )
                HorizontalDivider(color = colors.outlineVariant)
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddHewanClick,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Tambah Hewan", style = MaterialTheme.typography.labelLarge) },
                shape = TernakShapes.Button,
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 4.dp
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 18.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                ) {
                    item(key = "header") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Katalog Ternak",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Operator: ${session.username}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )

                            if (state.hasLoadedOnce && !state.isFiltered && state.items.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                CatalogSummaryStrip(
                                    total = state.totalCount,
                                    tersedia = state.tersediaCount,
                                    terjual = state.terjualCount
                                )
                            }
                        }
                    }

                    item(key = "search_and_filter") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = { Text("Cari nama atau jenis hewan...") },
                                singleLine = true,
                                shape = TernakShapes.Input,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Search,
                                        contentDescription = null,
                                        tint = colors.onSurfaceVariant
                                    )
                                },
                                trailingIcon = {
                                    if (state.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = onClearSearch) {
                                            Icon(
                                                imageVector = Icons.Outlined.Close,
                                                contentDescription = "Hapus kata kunci pencarian"
                                            )
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.primary,
                                    unfocusedBorderColor = colors.outlineVariant,
                                    focusedContainerColor = colors.surface,
                                    unfocusedContainerColor = colors.surface
                                ),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        keyboardController?.hide()
                                        onSubmitSearch()
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatusFilterOption(
                                    label = "Semua",
                                    selected = state.selectedStatus == null,
                                    onClick = { onStatusFilterChange(null) }
                                )
                                StatusFilterOption(
                                    label = HewanStatus.TERSEDIA.label,
                                    selected = state.selectedStatus == HewanStatus.TERSEDIA,
                                    onClick = { onStatusFilterChange(HewanStatus.TERSEDIA) }
                                )
                                StatusFilterOption(
                                    label = HewanStatus.TERJUAL.label,
                                    selected = state.selectedStatus == HewanStatus.TERJUAL,
                                    onClick = { onStatusFilterChange(HewanStatus.TERJUAL) }
                                )
                            }

                            if (state.isSearching) {
                                LinearProgressIndicator(
                                    color = colors.primary,
                                    trackColor = colors.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (state.hasLoadedOnce && state.isFiltered && !state.isLoading) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Menampilkan ${state.totalCount} hasil",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                    TextButton(
                                        onClick = onResetFilters,
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text("Reset filter", color = colors.tertiary)
                                    }
                                }
                            }
                        }
                    }

                    if (!state.feedbackMessage.isNullOrBlank()) {
                        item(key = "feedback") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                FeedbackBanner(
                                    message = state.feedbackMessage,
                                    tone = BannerTone.Success,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissFeedback,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Tutup notifikasi",
                                        tint = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (!state.errorMessage.isNullOrBlank() && state.items.isNotEmpty()) {
                        item(key = "inline_error") {
                            FeedbackBanner(
                                message = state.errorMessage,
                                tone = BannerTone.Error
                            )
                        }
                    }

                    when {
                        state.isLoading -> {
                            item(key = "loading") {
                                StateCard {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.5.dp,
                                        color = colors.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = "Memuat katalog hewan...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        !state.errorMessage.isNullOrBlank() && state.items.isEmpty() -> {
                            item(key = "error") {
                                StateCard {
                                    Text(
                                        text = "Gagal memuat katalog",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = state.errorMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    OutlinedButton(
                                        onClick = onRefresh,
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

                        state.items.isEmpty() && state.isFiltered -> {
                            item(key = "empty_filtered") {
                                StateCard {
                                    Text(
                                        text = "Tidak ada hewan yang cocok",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Ubah kata kunci pencarian atau reset filter status untuk melihat semua data.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    OutlinedButton(
                                        onClick = onResetFilters,
                                        shape = TernakShapes.Button,
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Reset Filter")
                                    }
                                }
                            }
                        }

                        state.items.isEmpty() -> {
                            item(key = "empty_initial") {
                                StateCard {
                                    Text(
                                        text = "Belum ada data hewan",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Tambahkan hewan pertama untuk mulai mencatat katalog peternakan.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = onAddHewanClick,
                                        shape = TernakShapes.Button,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = colors.primary,
                                            contentColor = colors.onPrimary
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Tambah Hewan")
                                    }
                                }
                            }
                        }

                        else -> {
                            items(
                                items = state.items,
                                key = { it.id }
                            ) { hewan ->
                                HewanLedgerCard(
                                    hewan = hewan,
                                    onClick = { onHewanClick(hewan.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogSummaryStrip(
    total: Int,
    tersedia: Int,
    terjual: Int
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.surface,
        shape = TernakShapes.Input,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp)
        ) {
            SummaryMetric(label = "Total", value = total, modifier = Modifier.weight(1f))
            VerticalDivider(
                color = colors.outlineVariant,
                modifier = Modifier.height(28.dp)
            )
            SummaryMetric(
                label = "Tersedia",
                value = tersedia,
                valueColor = colors.primary,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(
                color = colors.outlineVariant,
                modifier = Modifier.height(28.dp)
            )
            SummaryMetric(
                label = "Terjual",
                value = terjual,
                valueColor = colors.tertiary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatusFilterOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = TernakShapes.Stamp,
        leadingIcon = if (selected) {
            {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else {
            null
        },
        label = {
            Text(
                text = label,
                style = if (selected) MaterialTheme.typography.labelLarge else MaterialTheme.typography.labelMedium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.primaryContainer,
            selectedLabelColor = colors.onPrimaryContainer,
            selectedLeadingIconColor = colors.onPrimaryContainer,
            containerColor = colors.surface,
            labelColor = colors.onSurfaceVariant
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colors.outlineVariant,
            selectedBorderColor = colors.primary.copy(alpha = 0.5f)
        ),
        modifier = Modifier.heightIn(min = 44.dp)
    )
}

@Composable
private fun HewanLedgerCard(
    hewan: HewanDto,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        color = colors.surface,
        shape = TernakShapes.Card,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                )
                StatusStamp(status = hewan.statusEnum)
            }

            Spacer(modifier = Modifier.height(4.dp))

            val metaLine = buildString {
                append(hewan.jenis)
                if (!hewan.tanggalLahir.isNullOrBlank()) {
                    append("  |  Lahir ")
                    append(formatTanggalIndo(hewan.tanggalLahir))
                }
            }
            Text(
                text = metaLine,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
                Text(
                    text = "ID #${hewan.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StateCard(
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.surface,
        shape = TernakShapes.Card,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.padding(22.dp)
        ) {
            content()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    TernakKUTheme(darkTheme = false) {
        HomeScreen(
            session = UserSession("t", "1", "operator", "email@contoh.com"),
            state = HewanListUiState(
                isLoading = false,
                hasLoadedOnce = true,
                items = listOf(
                    HewanDto(1, "Limosin A1", "Sapi", "2024-05-10", 24500000, "tersedia"),
                    HewanDto(2, "Garut B3", "Domba", null, 4200000, "terjual")
                )
            ),
            isDarkTheme = false,
            onToggleTheme = {},
            onSearchQueryChange = {},
            onSubmitSearch = {},
            onClearSearch = {},
            onStatusFilterChange = {},
            onResetFilters = {},
            onRefresh = {},
            onDismissFeedback = {},
            onHewanClick = {},
            onAddHewanClick = {},
            onLogout = {}
        )
    }
}
