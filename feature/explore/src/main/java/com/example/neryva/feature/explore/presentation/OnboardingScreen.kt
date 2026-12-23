package com.example.neryva.feature.explore.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neryva.core.designsystem.component.NeryvaBrandWaves
import com.example.neryva.core.designsystem.component.NeryvaButton
import com.example.neryva.core.designsystem.component.NeryvaIntroButtonBrush
import com.example.neryva.feature.explore.R

private data class OnboardingContent(
    val background: Int,
    val eyebrow: String,
    val title: String,
    val description: String,
    val buttonLabel: String
)

@Composable
fun OnboardingScreen(
    step: Int,
    onSkipClick: () -> Unit,
    onNextClick: () -> Unit
) {
    val content = when (step) {
        1 -> OnboardingContent(
            background = R.drawable.ocean_background,
            eyebrow = "EXPLORAÇÃO",
            title = "Um oceano inteiro\npara descobrir.",
            description = "Explore a vida marinha e conheça os animais que percorrem nossos oceanos.",
            buttonLabel = "Próximo"
        )
        2 -> OnboardingContent(
            background = R.drawable.ocean_background2,
            eyebrow = "EXPLORAÇÃO",
            title = "Cada trajetória\nconta uma história.",
            description = "Acompanhe migrações e descubra como as rotas dos oceanos conectam vida marinha.",
            buttonLabel = "Próximo"
        )
        else -> OnboardingContent(
            background = R.drawable.ocean_background3,
            eyebrow = "BEM-VINDO",
            title = "Explore. Descubra.\nAcompanhe.",
            description = "Conheça espécies marinhas e encontre os animais que vivem em nossos oceanos.",
            buttonLabel = "Começar exploração"
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(content.background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x11030B16),
                        0.42f to Color(0x22030B16),
                        0.68f to Color(0xCC030B16),
                        1f to Color(0xFF030B16)
                    )
                )
        )
        NeryvaBrandWaves(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(145.dp)
                .offset(y = (-290).dp)
                .alpha(0.75f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 22.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Pular",
                    color = Color(0xFFF4FAFF),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable(role = Role.Button, onClick = onSkipClick)
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = content.eyebrow,
                color = Color(0xFF8BF5FF),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Text(
                text = content.title,
                color = Color(0xFFF4FAFF),
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 10.dp)
            )
            Text(
                text = content.description,
                color = Color(0xFFB7C9D8),
                fontSize = 13.sp,
                lineHeight = 19.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(26.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .width(if (index == step - 1) 14.dp else 8.dp)
                            .height(4.dp)
                            .background(
                                color = if (index == step - 1) Color(0xFF8BF5FF) else Color(0xFF315061),
                                shape = RoundedCornerShape(percent = 50)
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            NeryvaButton(
                label = content.buttonLabel,
                onClick = onNextClick,
                modifier = Modifier.fillMaxWidth(),
                background = NeryvaIntroButtonBrush,
                trailingContent = {
                    Text(
                        text = "→",
                        color = Color(0xFF030B16),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    }
}
