package com.example.unitask.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.unitask.R
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.viewmodel.LocationDenial
import com.example.unitask.ui.theme.Spacing

private const val LOCATION_PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

@Composable
fun NearbyLibrariesSection(
    librariesState: UiState<List<LibraryItem>>?,
    locationDenial: LocationDenial?,
    onFetchLibraries: () -> Unit,
    onPermissionDenied: (canAskAgain: Boolean) -> Unit
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onFetchLibraries()
        } else {
            // After a refusal, false means that the system will not show the request again.
            val canAskAgain = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, LOCATION_PERMISSION)
            onPermissionDenied(canAskAgain)
        }
    }
    // Returns at once when the permission is already granted.
    val requestLibraries = { permissionLauncher.launch(LOCATION_PERMISSION) }

    // The user may come back from the app settings with the permission granted.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val isGranted = ContextCompat.checkSelfPermission(context, LOCATION_PERMISSION) ==
            PackageManager.PERMISSION_GRANTED
        if (locationDenial != null && isGranted) onFetchLibraries()
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = stringResource(R.string.libraries_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        if (locationDenial != null) {
            LocationDeniedCard(
                denial = locationDenial,
                onAskAgain = requestLibraries,
                onOpenSettings = { context.openAppSettings() }
            )
        } else if (librariesState == null) {
            SectionCard {
                EmptyState(
                    icon = Icons.Outlined.Place,
                    text = stringResource(R.string.libraries_prompt),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(onClick = requestLibraries) {
                        Text(stringResource(R.string.libraries_find))
                    }
                }
            }
        } else {
            SectionStateContent(
                state = librariesState,
                emptyIcon = Icons.Outlined.Place,
                emptyText = stringResource(R.string.libraries_empty),
                onRetry = requestLibraries
            ) { libraries ->
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.medium),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(libraries, key = { it.id }) { library ->
                        LibraryCardItem(library = library)
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationDeniedCard(
    denial: LocationDenial,
    onAskAgain: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isPermanent = denial == LocationDenial.PERMANENT
    SectionCard {
        EmptyState(
            icon = Icons.Outlined.LocationOff,
            text = stringResource(
                if (isPermanent) R.string.libraries_permission_blocked else R.string.libraries_permission_denied
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isPermanent) {
                Button(onClick = onOpenSettings) {
                    Text(stringResource(R.string.action_open_settings))
                }
                // Closing the request without an answer looks the same as a permanent refusal.
                TextButton(onClick = onAskAgain) {
                    Text(stringResource(R.string.action_retry))
                }
            } else {
                Button(onClick = onAskAgain) {
                    Text(stringResource(R.string.libraries_allow_location))
                }
            }
        }
    }
}

private fun Context.openAppSettings() {
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))
    )
}

@Composable
fun LibraryCardItem(library: LibraryItem) {
    Card(
        modifier = Modifier.size(width = 175.dp, height = 125.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.medium),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.libraries_distance, library.distanceKm),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = library.name ?: stringResource(R.string.libraries_unnamed),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = library.address ?: stringResource(R.string.libraries_no_address),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
