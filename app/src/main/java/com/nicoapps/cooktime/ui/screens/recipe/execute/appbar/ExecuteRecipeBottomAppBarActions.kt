package com.nicoapps.cooktime.ui.screens.recipe.execute.appbar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.nicoapps.cooktime.R

@Composable
fun ExecuteRecipeBottomAppBarActions(
    keepScreenOn: Boolean,
    onResetClick: () -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit
) {
    IconButton(
        onClick = { onResetClick() }
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = stringResource(R.string.cd_uncheck_all)
        )
    }

    IconToggleButton(
        checked = keepScreenOn,
        onCheckedChange = onKeepScreenOnChange,
        colors = IconButtonDefaults.iconToggleButtonColors(
            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Icon(
            painter = painterResource(id = R.drawable.outline_light_mode_24),
            contentDescription = stringResource(R.string.cd_keep_screen_on)
        )
    }
}
