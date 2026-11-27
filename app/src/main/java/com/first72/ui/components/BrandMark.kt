package com.first72.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.ui.theme.BrandLogoRed
import com.first72.ui.theme.BrandNavy
import com.first72.ui.theme.First72Dimens

@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    Image(
        painter = painterResource(R.drawable.first72_mark),
        contentDescription = stringResource(R.string.cd_brand_logo),
        modifier = modifier.size(size),
    )
}

/** First72 wordmark — “First” navy / “72” logo-v3 red (#D1010C). */
@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleLarge,
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = BrandNavy, fontWeight = FontWeight.Bold)) {
                append(stringResource(R.string.brand_first))
            }
            withStyle(SpanStyle(color = BrandLogoRed, fontWeight = FontWeight.Bold)) {
                append(stringResource(R.string.brand_72))
            }
        },
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun BrandHeader(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BrandMark(size = First72Dimens.iconWell)
        BrandWordmark(modifier = Modifier.weight(1f, fill = false))
    }
}
