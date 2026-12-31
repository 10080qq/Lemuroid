package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.swordfish.lemuroid.app.shared.covers.CoverUtils
import com.swordfish.lemuroid.lib.library.db.entity.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LemuroidSmallGameImage(
    modifier: Modifier = Modifier,
    game: Game,
) {
    val context = LocalContext.current

    val fallbackDrawable =
        remember(game) {
            CoverUtils.getFallbackDrawable(game)
        }

    val fallbackPainter = rememberDrawablePainter(fallbackDrawable)

    val preview by produceState<java.io.File?>(null, game.fileName, game.lastPlayedAt) {
        value = withContext(Dispatchers.IO) { findLatestPreview(context, game) }
    }

    val previewPath = preview?.absolutePath
    val previewVersion = preview?.lastModified() ?: 0L

    val model =
        remember(context, previewPath, previewVersion, game.coverFrontUrl) {
            if (previewPath != null) {
                val key = "preview_small_${previewPath}_$previewVersion"
                ImageRequest
                    .Builder(context)
                    .data(java.io.File(previewPath))
                    .memoryCacheKey(key)
                    .diskCacheKey(key)
                    .build()
            } else {
                ImageRequest.Builder(context).data(game.coverFrontUrl).build()
            }
        }

    AsyncImage(
        model = model,
        contentDescription = game.title,
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(1.0f)
                .background(MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)),
        fallback = fallbackPainter,
        error = fallbackPainter,
        contentScale = ContentScale.Crop,
    )
}
