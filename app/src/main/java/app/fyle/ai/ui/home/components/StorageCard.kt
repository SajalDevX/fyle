package app.fyle.ai.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.fyle.ai.domain.model.StorageVolume
import app.fyle.ai.utils.formatSize

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageCard(
    volume: StorageVolume,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = volume.name, style = MaterialTheme.typography.bodyLarge)
            LinearProgressIndicator(
                progress = { volume.usedPercentage },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = "${formatSize(volume.usedSpace)} / ${formatSize(volume.totalSpace)}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
