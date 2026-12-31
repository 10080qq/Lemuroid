package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import com.swordfish.lemuroid.app.shared.covers.CoverUtils
import com.swordfish.lemuroid.lib.library.CoverArtPolicy
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.storage.DirectoriesManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal fun findLatestPreview(
    context: Context,
    game: Game,
): File? {
    val root = DirectoriesManager(context.applicationContext).getStatesPreviewDirectory()
    val prefix = "${game.fileName}.slot"
    return root
        .listFiles()
        ?.asSequence()
        ?.filter { it.isDirectory }
        ?.flatMap { it.listFiles()?.asSequence() ?: emptySequence() }
        ?.filter { it.isFile && it.name.startsWith(prefix) && it.name.endsWith(".jpg") }
        ?.maxByOrNull { it.lastModified() }
}

@Composable
fun LemuroidGameImage(
    modifier: Modifier = Modifier,
    game: Game,
) {
    val context = LocalContext.current

    val preview by produceState<File?>(initialValue = null, game.fileName, game.lastPlayedAt) {
        value = withContext(Dispatchers.IO) { findLatestPreview(context, game) }
    }

    val previewPath = preview?.absolutePath
    val previewVersion = preview?.lastModified() ?: 0L

    var failed by remember(game.coverFrontUrl, previewPath, previewVersion) {
        mutableStateOf(game.coverFrontUrl == null && previewPath == null)
    }

    val imageModifier =
        modifier
            .fillMaxWidth()
            .aspectRatio(CoverArtPolicy.aspectRatio(game))

    if (failed) {
        val fallback =
            remember(context, game.title, game.systemId) {
                CoverUtils.getDetailedFallbackDrawable(context, game)
            }
        Image(
            painter = rememberDrawablePainter(drawable = fallback),
            contentDescription = game.title,
            modifier = imageModifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        val model =
            remember(context, previewPath, previewVersion, game.coverFrontUrl) {
                if (previewPath != null) {
                    val key = "preview_${previewPath}_$previewVersion"
                    ImageRequest
                        .Builder(context)
                        .data(File(previewPath))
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
            modifier = imageModifier,
            onError = { failed = true },
            contentScale = ContentScale.Crop,
        )
    }
}
