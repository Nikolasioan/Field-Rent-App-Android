package com.sportspot.app.feature.company

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.filter.SportFilterRow
import com.sportspot.app.core.designsystem.components.image.RemoteImage
import com.sportspot.app.core.designsystem.components.rating.RatingBadge
import com.sportspot.app.core.designsystem.components.section.SectionHeader
import com.sportspot.app.core.designsystem.components.sport.coverIcon
import com.sportspot.app.core.designsystem.components.state.ErrorState
import com.sportspot.app.core.designsystem.components.state.LoadingState
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.layout.LightStatusBarIcons
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.CompanyDetail
import com.sportspot.app.core.model.FieldInfo
import com.sportspot.app.core.model.Sport
import com.sportspot.app.feature.company.components.AmenityList
import com.sportspot.app.feature.company.components.ContactActions
import com.sportspot.app.feature.company.components.DealsCard
import com.sportspot.app.feature.company.components.FieldCard
import com.sportspot.app.feature.company.components.PolicyCard
import com.sportspot.app.feature.reviews.components.RatingSummary
import com.sportspot.app.feature.reviews.components.ReviewItem

@Composable
fun CompanyScreen(
    onBack: () -> Unit,
    onBookField: (FieldInfo) -> Unit,
    onAllReviews: () -> Unit,
    onSignInRequired: () -> Unit,
    viewModel: CompanyViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.signInRequired.collect { onSignInRequired() } }

    val company = state.company
    when {
        company != null -> CompanyContent(
            company = company,
            state = state,
            onBack = onBack,
            onToggleFavorite = viewModel::toggleFavorite,
            onSportFilter = viewModel::setSportFilter,
            onBookField = onBookField,
            onAllReviews = onAllReviews,
        )
        // Back stays reachable while the page loads or after it fails.
        state.isLoading -> Box(Modifier.fillMaxSize().statusBarsPadding()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
            LoadingState()
        }
        state.error != null -> Box(Modifier.fillMaxSize().statusBarsPadding()) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
            ErrorState(state.error!!, onRetry = viewModel::load, modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
private fun CompanyContent(
    company: CompanyDetail,
    state: CompanyUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSportFilter: (Sport?) -> Unit,
    onBookField: (FieldInfo) -> Unit,
    onAllReviews: () -> Unit,
) {
    val context = LocalContext.current
    val shareText = stringResource(R.string.share_company, company.name, company.address, company.city)
    val fields = company.fields.filter { state.sportFilter == null || it.sport == state.sportFilter }

    // Once the cover has scrolled away, the floating buttons sit on a solid bar with the venue's name,
    // so they stay readable over the page and the player keeps track of where they are.
    val listState = rememberLazyListState()
    val coverPx = with(LocalDensity.current) { (CoverHeight - 96.dp).toPx() }
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > coverPx } }
    LightStatusBarIcons(enabled = !collapsed)
    val barColor by animateColorAsState(if (collapsed) MaterialTheme.colorScheme.surface else Color.Transparent, label = "bar")

    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(bottom = 32.dp)) {
            item(key = "cover") {
                Box {
                    RemoteImage(
                        company.coverUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(CoverHeight),
                        placeholderIcon = company.sports.coverIcon,
                    )
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, Color.Transparent))),
                    )
                }
            }
            item(key = "info") {
                Card(
                    modifier = Modifier.fillMaxWidth().offset(y = (-28).dp).padding(horizontal = Layout.gutter),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                ) {
                    Column(Modifier.padding(Spacing.lg)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (company.logoUrl != null) {
                                RemoteImage(company.logoUrl, null, Modifier.size(48.dp).clip(CircleShape))
                                Spacer(Modifier.width(12.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(company.name, style = MaterialTheme.typography.headlineSmall)
                                RatingBadge(company.ratingAvg, company.ratingCount)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${company.address}, ${company.city}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(Modifier.height(8.dp))
                        ContactActions(
                            phone = company.contact.phone,
                            email = company.contact.email,
                            website = company.contact.website,
                            latitude = company.latitude,
                            longitude = company.longitude,
                            name = company.name,
                            address = "${company.address}, ${company.city}",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            if (company.deals.isNotEmpty()) {
                item(key = "deals") {
                    Column(Modifier.padding(horizontal = Layout.gutter).padding(bottom = Spacing.sm)) {
                        SectionHeader(stringResource(R.string.company_deals))
                        DealsCard(company.deals, company.fields, company.currency)
                    }
                }
            }
            item(key = "fields-header") {
                Column {
                    SectionHeader(stringResource(R.string.company_fields), Modifier.padding(horizontal = Layout.gutter))
                    if (company.sports.size > 1) {
                        SportFilterRow(
                            selected = state.sportFilter,
                            onSelect = onSportFilter,
                            sports = company.sports,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                }
            }
            items(fields, key = { it.id }) { field ->
                FieldCard(
                    field = field,
                    onBook = { onBookField(field) },
                    modifier = Modifier.padding(horizontal = Layout.gutter, vertical = 6.dp),
                )
            }
            if (fields.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.company_no_fields),
                        modifier = Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.screen),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item(key = "policy") {
                Column(Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.md)) {
                    SectionHeader(stringResource(R.string.company_booking_info))
                    PolicyCard(company.cancellationHours, company.allowOnSitePayment, company.onlinePaymentAvailable)
                }
            }
            if (company.amenities.isNotEmpty()) {
                item(key = "amenities") {
                    Column(Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.sm)) {
                        SectionHeader(stringResource(R.string.company_amenities))
                        AmenityList(company.amenities)
                    }
                }
            }
            company.description?.takeIf { it.isNotBlank() }?.let { description ->
                item(key = "about") {
                    Column(Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.sm)) {
                        SectionHeader(stringResource(R.string.company_about))
                        Text(description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item(key = "reviews") {
                Column(Modifier.padding(horizontal = Layout.gutter, vertical = Spacing.sm)) {
                    SectionHeader(
                        stringResource(R.string.company_reviews),
                        actionLabel = stringResource(R.string.action_see_all),
                        onAction = onAllReviews,
                    )
                    state.reviewSummary?.let { RatingSummary(it, Modifier.padding(vertical = 8.dp)) }
                    if (state.topReviews.isEmpty()) {
                        Text(
                            stringResource(R.string.company_no_reviews),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 8.dp)) {
                        state.topReviews.forEach { ReviewItem(it) }
                    }
                }
            }
        }

        // Floating top actions over the cover image
        Row(
            Modifier
                .fillMaxWidth()
                .background(barColor)
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OverlayIconButton(collapsed, onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
            Box(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                androidx.compose.animation.AnimatedVisibility(visible = collapsed, enter = fadeIn(), exit = fadeOut()) {
                    Text(company.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            OverlayIconButton(collapsed, onClick = {
                val intent = android.content.Intent(android.content.Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                context.startActivity(android.content.Intent.createChooser(intent, null))
            }) { Icon(Icons.Outlined.Share, stringResource(R.string.cd_share)) }
            Spacer(Modifier.width(8.dp))
            OverlayIconButton(collapsed, onClick = onToggleFavorite) {
                Icon(
                    if (company.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    stringResource(if (company.isFavorite) R.string.cd_remove_favorite else R.string.cd_add_favorite),
                    tint = if (company.isFavorite) Color(0xFFFF5A5F) else LocalContentColor.current,
                )
            }
        }
    }
}

@Composable
private fun OverlayIconButton(onSolidBar: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    val container by animateColorAsState(if (onSolidBar) Color.Transparent else Color.Black.copy(alpha = 0.35f), label = "button")
    val contentColor by animateColorAsState(if (onSolidBar) MaterialTheme.colorScheme.onSurface else Color.White, label = "icon")
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(containerColor = container, contentColor = contentColor),
        content = content,
    )
}

private val CoverHeight = 260.dp
