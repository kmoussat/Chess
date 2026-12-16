package puech.moussat.netchess.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import puech.moussat.netchess.R

/** Nunito (SIL Open Font License) – a soft, rounded face that suits the board. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val Nunito = FontFamily(
    listOf(400, 500, 600, 700, 800).map { w ->
        Font(R.font.nunito, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
    },
)

private fun TextStyle.nun() = copy(fontFamily = Nunito)

val ChessTypography: Typography = Typography().let {
    it.copy(
        displayLarge = it.displayLarge.nun(), displayMedium = it.displayMedium.nun(), displaySmall = it.displaySmall.nun(),
        headlineLarge = it.headlineLarge.nun(), headlineMedium = it.headlineMedium.nun(), headlineSmall = it.headlineSmall.nun(),
        titleLarge = it.titleLarge.nun(), titleMedium = it.titleMedium.nun(), titleSmall = it.titleSmall.nun(),
        bodyLarge = it.bodyLarge.nun(), bodyMedium = it.bodyMedium.nun(), bodySmall = it.bodySmall.nun(),
        labelLarge = it.labelLarge.nun(), labelMedium = it.labelMedium.nun(), labelSmall = it.labelSmall.nun(),
    )
}
