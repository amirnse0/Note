package com.abbas.note.feature.note.presentation.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abbas.note.feature.note.R

sealed interface DrawerRoute {
    data object Notes : DrawerRoute
    data object Folders : DrawerRoute
    data class Label(val name: String) : DrawerRoute
    data object Archive : DrawerRoute
    data object Trash : DrawerRoute
    data class EditLabels(val startInCreateMode: Boolean) : DrawerRoute
    data object Settings : DrawerRoute
    data object AboutUs : DrawerRoute
    data class AddNote(
        val noteId: Long? = null,
        val defaultLabelName: String? = null,
        val folderId: Long = com.abbas.note.core.model.ROOT_FOLDER_ID,
        val fromFolders: Boolean = false,
    ) : DrawerRoute
}

@Composable
fun NoteNavigationDrawer(
    drawerState: DrawerState,
    currentRoute: DrawerRoute,
    labels: List<String>,
    onLabelClick: (String) -> Unit,
    onNotesClick: () -> Unit,
    onFoldersClick: () -> Unit,
    onEditLabelsClick: () -> Unit,
    onCreateLabelClick: () -> Unit,
    onArchiveClick: () -> Unit,
    onTrashClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutUsClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    ModalNavigationDrawer(
        drawerState = drawerState,
        modifier = modifier,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.fillMaxWidth(0.7f)
            ) {
                LazyColumn {
                    item {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(28.dp)
                        )
                    }
                    item {
                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.drawer_notes)) },
                            selected = currentRoute == DrawerRoute.Notes,
                            onClick = onNotesClick,
                            icon = { Icon(Icons.Outlined.Lightbulb, contentDescription = null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    item {
                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.drawer_folders)) },
                            selected = currentRoute == DrawerRoute.Folders,
                            onClick = onFoldersClick,
                            icon = { Icon(Icons.Outlined.Folder, contentDescription = null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.drawer_labels).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (labels.isNotEmpty()) {
                                TextButton(onClick = onEditLabelsClick) {
                                    Text(stringResource(R.string.drawer_edit))
                                }
                            }
                        }
                    }

                    items(labels) { label ->
                        NavigationDrawerItem(
                            label = { Text(label) },
                            selected = currentRoute == DrawerRoute.Label(label),
                            onClick = { onLabelClick(label) },
                            icon = { Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    item {
                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.drawer_create_new_label)) },
                            selected = false,
                            onClick = onCreateLabelClick,
                            icon = { Icon(Icons.Default.Add, contentDescription = null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }

                    item {
                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.archive_screen_title)) },
                            selected = currentRoute == DrawerRoute.Archive,
                            onClick = onArchiveClick,
                            icon = { Icon(Icons.Outlined.Archive, contentDescription = null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    item {
                        NavigationDrawerItem(
                            label = { Text(stringResource(R.string.trash_screen_title)) },
                            selected = currentRoute == DrawerRoute.Trash,
                            onClick = onTrashClick,
                            icon = { Icon(Icons.Outlined.Delete, contentDescription = null) },
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }

                    if (com.abbas.note.core.common.FeatureFlags.IS_SETTINGS_ENABLED) {
                        item {
                            NavigationDrawerItem(
                                label = { Text(stringResource(R.string.drawer_settings)) },
                                selected = currentRoute == DrawerRoute.Settings,
                                onClick = onSettingsClick,
                                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }

                    if (com.abbas.note.core.common.FeatureFlags.IS_ABOUT_US_ENABLED) {
                        item {
                            NavigationDrawerItem(
                                label = { Text(stringResource(R.string.drawer_about_us)) },
                                selected = currentRoute == DrawerRoute.AboutUs,
                                onClick = onAboutUsClick,
                                icon = { Icon(Icons.Default.Info, contentDescription = null) },
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        },
        content = content
    )
}

@Preview(showBackground = true)
@Composable
fun NoteNavigationDrawerNoLabelsPreview() {
    MaterialTheme {
        NoteNavigationDrawer(
            drawerState = DrawerState(DrawerValue.Open),
            currentRoute = DrawerRoute.Notes,
            labels = emptyList(),
            onLabelClick = {},
            onNotesClick = {},
            onFoldersClick = {},
            onEditLabelsClick = {},
            onCreateLabelClick = {},
            onArchiveClick = {},
            onTrashClick = {},
            onSettingsClick = {},
            onAboutUsClick = {}
        ) {
            // Mock content
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NoteNavigationDrawerWithLabelsPreview() {
    MaterialTheme {
        NoteNavigationDrawer(
            drawerState = DrawerState(DrawerValue.Open),
            currentRoute = DrawerRoute.Label("Work"),
            labels = listOf("Personal", "Work", "Ideas"),
            onLabelClick = {},
            onNotesClick = {},
            onFoldersClick = {},
            onEditLabelsClick = {},
            onCreateLabelClick = {},
            onArchiveClick = {},
            onTrashClick = {},
            onSettingsClick = {},
            onAboutUsClick = {}
        ) {
            // Mock content
        }
    }
}
