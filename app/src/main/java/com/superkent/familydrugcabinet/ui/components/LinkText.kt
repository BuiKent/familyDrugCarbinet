package com.superkent.familydrugcabinet.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow

/**
 * Replacement for deprecated ClickableText that still lets callers
 * react to annotation offsets.
 * 
 * Useful for handling clickable links in text with annotations (e.g., URLs).
 * 
 * Usage example:
 * ```kotlin
 * val annotatedText = buildAnnotatedString {
 *     append("By continuing, you agree to our ")
 *     pushStringAnnotation(tag = "URL", annotation = "https://example.com/privacy")
 *     withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary)) {
 *         append("Privacy Policy")
 *     }
 *     pop()
 * }
 * 
 * ClickableAnnotationText(
 *     text = annotatedText,
 *     onClick = { offset ->
 *         annotatedText.getStringAnnotations(tag = "URL", start = offset, end = offset)
 *             .firstOrNull()?.let { annotation ->
 *                 // Handle URL click
 *             }
 *     }
 * )
 * ```
 */
@Composable
fun ClickableAnnotationText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
    onClick: (Int) -> Unit
) {
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        modifier = modifier.pointerInput(text) {
            detectTapGestures { position ->
                layoutResult?.let { result ->
                    val offset = result.getOffsetForPosition(position)
                    onClick(offset)
                }
            }
        },
        style = style,
        softWrap = softWrap,
        overflow = overflow,
        maxLines = maxLines,
        onTextLayout = { layoutResult = it }
    )
}
