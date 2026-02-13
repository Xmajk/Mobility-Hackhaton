package cz.cvut.fel.zan.trive.ui.screens

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem

@Composable
fun MainBottomNavigation(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentRoute: String?,
) {
    NavigationBar {
        mainBottomNavigationItems.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(item.iconId),
                        contentDescription = item.contentDescription,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedTextColor = MaterialTheme.colorScheme.primary,
                ),
                selected = item.route == currentRoute,
                onClick = item.onClick,
            )
        }
    }
}

@Composable
fun CustomIconButton(onClick: () -> Unit, painter: Painter, description: String){
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor =  MaterialTheme.colorScheme.primary,
        ),
    ) {
        Icon(painter = painter, contentDescription = description)
    }
}

@Composable
fun CustomIconButton(onClick: () -> Unit, painter: ImageVector, description: String){
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor =  MaterialTheme.colorScheme.primary,
        ),
    ) {
        Icon(painter, contentDescription = description)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Title(ttext: String){
    TopAppBar(
        title = {
            Text(text = ttext)
        },
    )
}