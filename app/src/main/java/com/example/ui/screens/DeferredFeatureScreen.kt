package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.KokoroUiState
import com.example.ui.components.KokoroPanel
import com.example.ui.components.KokoroPrimaryButton
import com.example.ui.theme.KokoroIcons
import com.example.ui.theme.KokoroThemeTokens

@Composable
fun DeferredFeatureScreen(
    routeKey: String,
    uiState: KokoroUiState,
    onBackToLessons: () -> Unit
) {
    val colors = KokoroThemeTokens.colors
    val t = uiState::t
    val infoKey = when (routeKey) {
        "speak" -> "deferredSpeakInfo"
        "tutor" -> "deferredTutorInfo"
        else -> "deferredCloudInfo"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paper),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item(key = "deferred_$routeKey") {
            KokoroPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.65f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.paperSubtle)
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (routeKey == "tutor") R.drawable.art_cast else R.drawable.art_fuji
                            ),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.tint
                    ) {
                        Text(
                            text = t("deferredBadge"),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Text(
                        text = t(routeKey),
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.ink,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = t(infoKey),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.soft,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    KokoroPrimaryButton(
                        text = t("courses"),
                        icon = KokoroIcons.BookOpen,
                        onClick = onBackToLessons,
                        testTag = "deferred_back_courses"
                    )
                }
            }
        }
    }
}
