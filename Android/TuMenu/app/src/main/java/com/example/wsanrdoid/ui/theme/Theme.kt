
package com.example.wsanrdoid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TuMenuColors = lightColorScheme(

    primary = NaranjaPrincipal,
    onPrimary = Blanco,

    primaryContainer = NaranjaSuave,
    onPrimaryContainer = CafeOscuro,

    secondary = CafeOscuro,
    onSecondary = Blanco,

    secondaryContainer = CafeSuave,
    onSecondaryContainer = CafeOscuro,

    tertiary = VerdeDisponible,
    onTertiary = Blanco,

    background = FondoCrema,
    onBackground = TextoPrincipal,

    surface = Blanco,
    onSurface = TextoPrincipal,

    surfaceVariant = CafeSuave,
    onSurfaceVariant = TextoSecundario,

    outline = ColorBorde,
    outlineVariant = ColorBorde,

    error = RojoError,
    onError = Blanco,

    errorContainer = RojoSuave,
    onErrorContainer = RojoError
)

@Composable
fun TuMenuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TuMenuColors,
        typography = Typography,
        content = content
    )
}
