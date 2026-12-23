// Modified for TG-Cloud, a fork of TeleDrive.
package com.drdisagree.teledrive.presentation.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.Density
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography

@Composable
fun MarkdownText(
    text: String,
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
    textScale: Float = 1f,
    compactHeadings: Boolean = false
) {
    val density = LocalDensity.current
    val openUrl by rememberUpdatedState(onOpenUrl)
    val uriHandler = remember {
        object : UriHandler {
            override fun openUri(uri: String) = openUrl(uri)
        }
    }

    CompositionLocalProvider(
        LocalUriHandler provides uriHandler,
        LocalDensity provides Density(density.density, density.fontScale * textScale)
    ) {
        if (compactHeadings) {
            val type = MaterialTheme.typography
            Markdown(
                content = text,
                typography = markdownTypography(
                    h1 = type.headlineSmall,
                    h2 = type.titleLarge,
                    h3 = type.titleMedium,
                    h4 = type.titleMedium,
                    h5 = type.titleSmall,
                    h6 = type.titleSmall
                ),
                modifier = modifier.fillMaxWidth()
            )
        } else {
            Markdown(content = text, modifier = modifier.fillMaxWidth())
        }
    }
}
