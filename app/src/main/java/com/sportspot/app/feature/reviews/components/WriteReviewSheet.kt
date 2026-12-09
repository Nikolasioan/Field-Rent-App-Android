package com.sportspot.app.feature.reviews.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sportspot.app.R
import com.sportspot.app.core.designsystem.components.button.PrimaryButton
import com.sportspot.app.core.designsystem.components.rating.RatingInput
import com.sportspot.app.core.designsystem.components.sheet.AppBottomSheet
import com.sportspot.app.core.designsystem.components.textfield.AppTextField
import com.sportspot.app.core.designsystem.layout.Layout
import com.sportspot.app.core.designsystem.theme.Spacing
import com.sportspot.app.core.model.Review

@Composable
fun WriteReviewSheet(
    existing: Review?,
    saving: Boolean,
    onSave: (Int, String) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var rating by rememberSaveable { mutableIntStateOf(existing?.rating ?: 0) }
    var comment by rememberSaveable { mutableStateOf(existing?.comment.orEmpty()) }
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.padding(horizontal = Layout.gutter).padding(bottom = Spacing.xl).navigationBarsPadding().imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(if (existing == null) R.string.review_write_title else R.string.review_edit_title),
                style = MaterialTheme.typography.titleLarge,
            )
            RatingInput(rating, { rating = it })
            AppTextField(
                value = comment,
                onValueChange = { comment = it },
                label = stringResource(R.string.review_comment_label),
                singleLine = false,
                minLines = 4,
                maxLength = 1000,
                supportingText = "${comment.length}/1000",
            )
            PrimaryButton(
                text = stringResource(R.string.review_publish),
                onClick = { onSave(rating, comment) },
                enabled = rating > 0,
                loading = saving,
            )
            if (existing != null) {
                TextButton(onClick = onDelete, enabled = !saving) {
                    Text(stringResource(R.string.review_delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun ReplySheet(review: Review, saving: Boolean, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable(review.id) { mutableStateOf(review.ownerReply.orEmpty()) }
    AppBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.padding(horizontal = Layout.gutter).padding(bottom = Spacing.xl).navigationBarsPadding().imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.review_reply_title), style = MaterialTheme.typography.titleLarge)
            ReviewItem(review.copy(ownerReply = null))
            AppTextField(
                value = text,
                onValueChange = { text = it },
                label = stringResource(R.string.review_reply_label),
                singleLine = false,
                minLines = 3,
                maxLength = 1000,
            )
            PrimaryButton(stringResource(R.string.review_reply_publish), onClick = { onSave(text) }, loading = saving)
        }
    }
}
