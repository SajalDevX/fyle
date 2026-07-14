package app.fyle.ai.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.ui.graphics.vector.ImageVector

enum class CategoryType(
    val displayName: String,
    val icon: ImageVector
) {
    IMAGES("Images", Icons.Default.Image),
    VIDEOS("Videos", Icons.Default.Movie),
    AUDIO("Audio", Icons.Default.Audiotrack),
    DOCUMENTS("Documents", Icons.Default.Description),
    DOWNLOADS("Downloads", Icons.Default.Download)
}
