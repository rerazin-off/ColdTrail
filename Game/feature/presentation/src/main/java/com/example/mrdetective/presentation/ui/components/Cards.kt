package com.example.mrdetective.presentation.ui.components
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.SubcomposeAsyncImage
import com.example.mrdetective.presentation.R
import com.example.mrdetective.presentation.ui.theme.AppShapes
import com.example.mrdetective.presentation.ui.theme.AppTheme
import com.example.mrdetective.presentation.ui.theme.Spacing

/** Отображает контейнер карточки по теме с необязательной обводкой. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
    padding: androidx.compose.ui.unit.Dp = Spacing.md,
    content: @Composable () -> Unit,
) {
    val c = AppTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapes.card,
        color = c.surface,
        contentColor = c.text,
        border = if (outlined) BorderStroke(1.dp, c.outline) else null,
    ) {
        Box(modifier = Modifier.padding(padding)) { content() }
    }
}

/** Отображает заголовок, вступление и прогресс расследования. */
@Composable
fun CaseCard(
    title: String,
    intro: String,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            Text(intro, style = MaterialTheme.typography.bodyLarge, color = AppTheme.colors.text2)
            AppButton(text = stringResource(R.string.start_investigation), onClick = onStart)
        }
    }
}

/** Отображает место для аватара, имя, описание и действие для начала диалога. */
@Composable
fun SuspectCard(
    name: String,
    description: String,
    onInterrogate: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    avatar: @Composable () -> Unit = { SuspectPhoto(name, null, Modifier.fillMaxWidth().height(118.dp)) },
) {
    AppCard(modifier, outlined = true, padding = Spacing.sm) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(0.34f), contentAlignment = Alignment.Center) {
                avatar()
            }
            Column(Modifier.weight(0.66f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(name, style = MaterialTheme.typography.headlineMedium)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = AppTheme.colors.text2,
                )
                AppButton(stringResource(R.string.open_dialogue), onInterrogate, enabled = enabled, compact = true)
            }
        }
    }
}

// Карточка улики: изображение (слот), название, описание.

/** Отображает название и описание улики. */
@Composable
fun ClueCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    image: @Composable () -> Unit = { CluePhoto(null, Modifier.size(64.dp)) },
) {
    AppCard(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            image()
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = AppTheme.colors.text2)
            }
        }
    }
}

/** Показывает портрет или первую букву имени, пока фото недоступно. */
@Composable
internal fun SuspectPhoto(
    name: String,
    photoUrl: String?,
    modifier: Modifier,
) {
    val colors = AppTheme.colors
    val fallback: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            Text(name.take(1), style = MaterialTheme.typography.titleMedium, color = colors.onPrimary)
        }
    }
    Box(modifier.clip(AppShapes.control).background(colors.primary), contentAlignment = Alignment.Center) {
        if (photoUrl == null) {
            fallback()
        } else {
            SubcomposeAsyncImage(
                model = photoUrl,
                contentDescription = name,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                loading = { fallback() },
                error = { fallback() },
            )
        }
    }
}

/** Показывает изображение улики с сохранением пропорций. */
@Composable
internal fun CluePhoto(
    imageUrl: String?,
    modifier: Modifier,
) {
    Box(modifier.clip(AppShapes.control).background(AppTheme.colors.surface2)) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}
