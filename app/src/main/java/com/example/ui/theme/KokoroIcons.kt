package com.example.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Targeted lightweight vector icon set replacing material-icons-extended (~14MB savings in APK).
 * Combines core Material icons with crisp 24dp vector paths styled for KOKORO 4.6.
 */
object KokoroIcons {
    val Home = Icons.Filled.Home
    val Edit = Icons.Filled.Edit
    val Search = Icons.Filled.Search
    val Settings = Icons.Filled.Settings
    val Menu = Icons.Filled.Menu
    val Play = Icons.Filled.PlayArrow
    val Check = Icons.Filled.Check
    val Close = Icons.Filled.Close
    val Add = Icons.Filled.Add
    val Info = Icons.Filled.Info
    val Star = Icons.Filled.Star
    val Refresh = Icons.Filled.Refresh
    val ArrowForward = Icons.AutoMirrored.Filled.ArrowForward
    val ChevronRight = Icons.AutoMirrored.Filled.KeyboardArrowRight
    val ChevronDown = Icons.Filled.KeyboardArrowDown
    val ChevronUp = Icons.Filled.KeyboardArrowUp

    val Remove: ImageVector by lazy {
        vector("Remove") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 13f); lineTo(5f, 13f); lineTo(5f, 11f); lineTo(19f, 11f); close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        vector("Pause") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f); lineTo(10f, 19f); lineTo(10f, 5f); lineTo(6f, 5f); close()
                moveTo(14f, 5f); lineTo(14f, 19f); lineTo(18f, 19f); lineTo(18f, 5f); close()
            }
        }
    }

    val BookOpen: ImageVector by lazy {
        vector("BookOpen") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 5f); curveTo(19.89f, 4.65f, 18.67f, 4.5f, 17.5f, 4.5f)
                curveTo(15.55f, 4.5f, 13.45f, 4.9f, 12f, 6f)
                curveTo(10.55f, 4.9f, 8.45f, 4.5f, 6.5f, 4.5f)
                curveTo(4.55f, 4.5f, 2.45f, 4.9f, 1f, 6f)
                lineTo(1f, 20.65f); curveTo(1f, 20.9f, 1.25f, 21.15f, 1.5f, 21.15f)
                curveTo(1.6f, 21.15f, 1.65f, 21.1f, 1.75f, 21.1f)
                curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
                curveTo(8.45f, 20f, 10.55f, 20.4f, 12f, 21.5f)
                curveTo(13.35f, 20.65f, 15.8f, 20f, 17.5f, 20f)
                curveTo(19.15f, 20f, 20.85f, 20.3f, 22.25f, 21.05f)
                curveTo(22.35f, 21.1f, 22.4f, 21.1f, 22.5f, 21.1f)
                curveTo(22.75f, 21.1f, 23f, 20.85f, 23f, 20.6f)
                lineTo(23f, 6f); curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21f, 5f); close()
                moveTo(21f, 18.5f); curveTo(19.9f, 18.15f, 18.7f, 18f, 17.5f, 18f)
                curveTo(15.8f, 18f, 13.35f, 18.65f, 12f, 19.5f)
                lineTo(12f, 8f); curveTo(13.35f, 7.15f, 15.8f, 6.5f, 17.5f, 6.5f)
                curveTo(18.7f, 6.5f, 19.9f, 6.65f, 21f, 7f); lineTo(21f, 18.5f); close()
            }
        }
    }

    val Book: ImageVector by lazy {
        vector("Book") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 2f); lineTo(6f, 2f); curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                lineTo(4f, 20f); curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                lineTo(18f, 22f); curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                lineTo(20f, 4f); curveTo(20f, 2.9f, 19.1f, 2f, 18f, 2f); close()
                moveTo(6f, 4f); lineTo(11f, 4f); lineTo(11f, 12f); lineTo(8.5f, 10.5f)
                lineTo(6f, 12f); lineTo(6f, 4f); close()
            }
        }
    }

    val Layers: ImageVector by lazy {
        vector("Layers") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.99f, 18.54f); lineTo(4.62f, 12.81f); lineTo(3f, 14.07f)
                lineTo(12f, 21.07f); lineTo(21f, 14.07f); lineTo(19.37f, 12.8f)
                lineTo(11.99f, 18.54f); close()
                moveTo(12f, 16f); lineTo(19.36f, 10.27f); lineTo(21f, 9f)
                lineTo(12f, 2f); lineTo(3f, 9f); lineTo(4.63f, 10.27f); lineTo(12f, 16f); close()
            }
        }
    }

    val Checklist: ImageVector by lazy {
        vector("Checklist") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(22f, 7f); lineTo(13f, 7f); lineTo(13f, 9f); lineTo(22f, 9f); close()
                moveTo(22f, 15f); lineTo(13f, 15f); lineTo(13f, 17f); lineTo(22f, 17f); close()
                moveTo(5.54f, 11f); lineTo(2f, 7.46f); lineTo(3.41f, 6.05f)
                lineTo(5.53f, 8.17f); lineTo(9.77f, 3.93f); lineTo(11.18f, 5.34f); close()
                moveTo(5.54f, 19f); lineTo(2f, 15.46f); lineTo(3.41f, 14.05f)
                lineTo(5.53f, 16.17f); lineTo(9.77f, 11.93f); lineTo(11.18f, 13.34f); close()
            }
        }
    }

    val Assignment: ImageVector by lazy {
        vector("Assignment") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 3f); lineTo(14.82f, 3f)
                curveTo(14.4f, 1.84f, 13.3f, 1f, 12f, 1f)
                curveTo(10.7f, 1f, 9.6f, 1.84f, 9.18f, 3f)
                lineTo(5f, 3f); curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
                lineTo(3f, 19f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
                lineTo(19f, 21f); curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
                lineTo(21f, 5f); curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f); close()
                moveTo(12f, 3f); curveTo(12.55f, 3f, 13f, 3.45f, 13f, 4f)
                curveTo(13f, 4.55f, 12.55f, 5f, 12f, 5f)
                curveTo(11.45f, 5f, 11f, 4.55f, 11f, 4f)
                curveTo(11f, 3.45f, 11.45f, 3f, 12f, 3f); close()
                moveTo(14f, 17f); lineTo(7f, 17f); lineTo(7f, 15f); lineTo(14f, 15f); close()
                moveTo(17f, 13f); lineTo(7f, 13f); lineTo(7f, 11f); lineTo(17f, 11f); close()
                moveTo(17f, 9f); lineTo(7f, 9f); lineTo(7f, 7f); lineTo(17f, 7f); close()
            }
        }
    }

    val Headphones: ImageVector by lazy {
        vector("Headphones") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                lineTo(3f, 19f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
                lineTo(9f, 21f); lineTo(9f, 13f); lineTo(5f, 13f); lineTo(5f, 12f)
                curveTo(5f, 8.13f, 8.13f, 5f, 12f, 5f)
                curveTo(15.87f, 5f, 19f, 8.13f, 19f, 12f)
                lineTo(19f, 13f); lineTo(15f, 13f); lineTo(15f, 21f)
                lineTo(19f, 21f); curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
                lineTo(21f, 12f); curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f); close()
            }
        }
    }

    val Brush: ImageVector by lazy {
        vector("Brush") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 14f); curveTo(5.34f, 14f, 4f, 15.34f, 4f, 17f)
                curveTo(4f, 18.31f, 2.84f, 19f, 2f, 19f)
                curveTo(2.92f, 20.22f, 4.49f, 21f, 6f, 21f)
                curveTo(8.21f, 21f, 10f, 19.21f, 10f, 17f)
                curveTo(10f, 15.34f, 8.66f, 14f, 7f, 14f); close()
                moveTo(20.71f, 4.63f); lineTo(19.37f, 3.29f)
                curveTo(18.98f, 2.9f, 18.35f, 2.9f, 17.96f, 3.29f)
                lineTo(9f, 12.25f); lineTo(11.75f, 15f)
                lineTo(20.71f, 6.04f); curveTo(21.1f, 5.65f, 21.1f, 5.02f, 20.71f, 4.63f); close()
            }
        }
    }

    val Mic: ImageVector by lazy {
        vector("Mic") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 14f); curveTo(13.66f, 14f, 15f, 12.66f, 15f, 11f)
                lineTo(15f, 5f); curveTo(15f, 3.34f, 13.66f, 2f, 12f, 2f)
                curveTo(10.34f, 2f, 9f, 3.34f, 9f, 5f)
                lineTo(9f, 11f); curveTo(9f, 12.66f, 10.34f, 14f, 12f, 14f); close()
                moveTo(17f, 11f); curveTo(17f, 13.76f, 14.76f, 16f, 12f, 16f)
                curveTo(9.24f, 16f, 7f, 13.76f, 7f, 11f)
                lineTo(5f, 11f); curveTo(5f, 14.53f, 7.61f, 17.43f, 11f, 17.92f)
                lineTo(11f, 21f); lineTo(13f, 21f); lineTo(13f, 17.92f)
                curveTo(16.39f, 17.43f, 19f, 14.53f, 19f, 11f); close()
            }
        }
    }

    val Forum: ImageVector by lazy {
        vector("Forum") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 6f); lineTo(19f, 6f); lineTo(19f, 15f); lineTo(6f, 15f)
                lineTo(6f, 17f); curveTo(6f, 17.55f, 6.45f, 18f, 7f, 18f)
                lineTo(18f, 18f); lineTo(22f, 22f); lineTo(22f, 7f)
                curveTo(22f, 6.45f, 21.55f, 6f, 21f, 6f); close()
                moveTo(17f, 12f); lineTo(17f, 3f); curveTo(17f, 2.45f, 16.55f, 2f, 16f, 2f)
                lineTo(3f, 2f); curveTo(2.45f, 2f, 2f, 2.45f, 2f, 3f)
                lineTo(2f, 17f); lineTo(6f, 13f); lineTo(16f, 13f)
                curveTo(16.55f, 13f, 17f, 12.55f, 17f, 12f); close()
            }
        }
    }

    val BarChart: ImageVector by lazy {
        vector("BarChart") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 9f); lineTo(8f, 9f); lineTo(8f, 20f); lineTo(4f, 20f); close()
                moveTo(10f, 4f); lineTo(14f, 4f); lineTo(14f, 20f); lineTo(10f, 20f); close()
                moveTo(16f, 13f); lineTo(20f, 13f); lineTo(20f, 20f); lineTo(16f, 20f); close()
            }
        }
    }

    val CloudOff: ImageVector by lazy {
        vector("CloudOff") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.35f, 10.04f); curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
                curveTo(10.52f, 4f, 9.15f, 4.43f, 7.99f, 5.17f)
                lineTo(9.45f, 6.63f); curveTo(10.22f, 6.23f, 11.08f, 6f, 12f, 6f)
                curveTo(15.04f, 6f, 17.5f, 8.46f, 17.5f, 11.5f); lineTo(17.5f, 12f)
                lineTo(19f, 12f); curveTo(20.66f, 12f, 22f, 13.34f, 22f, 15f)
                curveTo(22f, 16.13f, 21.37f, 17.11f, 20.44f, 17.62f)
                lineTo(21.86f, 19.04f); curveTo(23.16f, 18.14f, 24f, 16.67f, 24f, 15f)
                curveTo(24f, 12.36f, 21.95f, 10.22f, 19.35f, 10.04f); close()
                moveTo(3f, 5.27f); lineTo(5.75f, 8.02f)
                curveTo(2.56f, 8.15f, 0f, 10.77f, 0f, 14f)
                curveTo(0f, 17.31f, 2.69f, 20f, 6f, 20f)
                lineTo(17.73f, 20f); lineTo(19.73f, 22f); lineTo(21f, 20.73f)
                lineTo(4.27f, 4f); lineTo(3f, 5.27f); close()
            }
        }
    }

    val DarkMode: ImageVector by lazy {
        vector("DarkMode") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                curveTo(15.72f, 21f, 18.91f, 18.74f, 20.28f, 15.52f)
                curveTo(19.22f, 15.83f, 18.1f, 16f, 16.94f, 16f)
                curveTo(11.97f, 16f, 7.94f, 11.97f, 7.94f, 7f)
                curveTo(7.94f, 5.56f, 8.28f, 4.2f, 8.88f, 3f)
                curveTo(9.9f, 3f, 10.94f, 3f, 12f, 3f); close()
            }
        }
    }

    val LightMode: ImageVector by lazy {
        vector("LightMode") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 7f); curveTo(9.24f, 7f, 7f, 9.24f, 7f, 12f)
                curveTo(7f, 14.76f, 9.24f, 17f, 12f, 17f)
                curveTo(14.76f, 17f, 17f, 14.76f, 17f, 12f)
                curveTo(17f, 9.24f, 14.76f, 7f, 12f, 7f); close()
                moveTo(11f, 1f); lineTo(13f, 1f); lineTo(13f, 4f); lineTo(11f, 4f); close()
                moveTo(11f, 20f); lineTo(13f, 20f); lineTo(13f, 23f); lineTo(11f, 23f); close()
                moveTo(1f, 11f); lineTo(4f, 11f); lineTo(4f, 13f); lineTo(1f, 13f); close()
                moveTo(20f, 11f); lineTo(23f, 11f); lineTo(23f, 13f); lineTo(20f, 13f); close()
                moveTo(4.22f, 5.64f); lineTo(5.64f, 4.22f); lineTo(7.76f, 6.34f); lineTo(6.34f, 7.76f); close()
                moveTo(16.24f, 17.66f); lineTo(17.66f, 16.24f); lineTo(19.78f, 18.36f); lineTo(18.36f, 19.78f); close()
                moveTo(17.66f, 7.76f); lineTo(16.24f, 6.34f); lineTo(18.36f, 4.22f); lineTo(19.78f, 5.64f); close()
                moveTo(6.34f, 16.24f); lineTo(7.76f, 17.66f); lineTo(5.64f, 19.78f); lineTo(4.22f, 18.36f); close()
            }
        }
    }

    val Bookmark: ImageVector by lazy {
        vector("Bookmark") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 3f); lineTo(7f, 3f); curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
                lineTo(5f, 21f); lineTo(12f, 18f); lineTo(19f, 21f); lineTo(19f, 5f)
                curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f); close()
            }
        }
    }

    val BookmarkBorder: ImageVector by lazy {
        vector("BookmarkBorder") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 3f); lineTo(7f, 3f); curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
                lineTo(5f, 21f); lineTo(12f, 18f); lineTo(19f, 21f); lineTo(19f, 5f)
                curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f); close()
                moveTo(17f, 18f); lineTo(12f, 15.82f); lineTo(7f, 18f); lineTo(7f, 5f); lineTo(17f, 5f); close()
            }
        }
    }

    val Visibility: ImageVector by lazy {
        vector("Visibility") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 4.5f); curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
                curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
                curveTo(17f, 19.5f, 21.27f, 16.39f, 23f, 12f)
                curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f); close()
                moveTo(12f, 17f); curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
                curveTo(7f, 9.24f, 9.24f, 7f, 12f, 7f)
                curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
                curveTo(17f, 14.76f, 14.76f, 17f, 12f, 17f); close()
                moveTo(12f, 9f); curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f); close()
            }
        }
    }

    val VisibilityOff: ImageVector by lazy {
        vector("VisibilityOff") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 7f); curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
                curveTo(17f, 12.65f, 16.87f, 13.26f, 16.64f, 13.83f)
                lineTo(19.56f, 16.75f); curveTo(21.07f, 15.49f, 22.26f, 13.86f, 23f, 12f)
                curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
                curveTo(10.6f, 4.5f, 9.26f, 4.75f, 8.04f, 5.2f)
                lineTo(10.2f, 7.36f); curveTo(10.74f, 7.13f, 11.35f, 7f, 12f, 7f); close()
                moveTo(2f, 4.27f); lineTo(4.28f, 6.55f); lineTo(4.74f, 7.01f)
                curveTo(3.08f, 8.3f, 1.78f, 10.02f, 1f, 12f)
                curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
                curveTo(13.55f, 19.5f, 15.03f, 19.2f, 16.38f, 18.66f)
                lineTo(16.8f, 19.08f); lineTo(19.73f, 22f); lineTo(21f, 20.73f)
                lineTo(3.27f, 3f); lineTo(2f, 4.27f); close()
            }
        }
    }

    val Flame: ImageVector by lazy {
        vector("Flame") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(13.5f, 0.67f); curveTo(13.5f, 0.67f, 14.24f, 3.32f, 14.24f, 5.47f)
                curveTo(14.24f, 7.53f, 12.89f, 9.2f, 10.83f, 9.2f)
                curveTo(8.76f, 9.2f, 7.2f, 7.53f, 7.2f, 5.47f)
                lineTo(7.23f, 5.11f); curveTo(5.21f, 7.51f, 4f, 10.62f, 4f, 14f)
                curveTo(4f, 18.42f, 7.58f, 22f, 12f, 22f)
                curveTo(16.42f, 22f, 20f, 18.42f, 20f, 14f)
                curveTo(20f, 8.61f, 17.41f, 3.8f, 13.5f, 0.67f); close()
                moveTo(11.71f, 19f); curveTo(9.93f, 19f, 8.49f, 17.6f, 8.49f, 15.84f)
                curveTo(8.49f, 14.22f, 9.54f, 13.08f, 11.3f, 12.72f)
                curveTo(13.07f, 12.36f, 14.9f, 11.51f, 15.92f, 10.14f)
                curveTo(16.31f, 11.43f, 16.51f, 12.79f, 16.51f, 14.2f)
                curveTo(16.51f, 16.85f, 14.36f, 19f, 11.71f, 19f); close()
            }
        }
    }

    val Trophy: ImageVector by lazy {
        vector("Trophy") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 5f); lineTo(17f, 5f); lineTo(17f, 3f); lineTo(7f, 3f); lineTo(7f, 5f)
                lineTo(5f, 5f); curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f); lineTo(3f, 8f)
                curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
                curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f)
                lineTo(11f, 19f); lineTo(7f, 19f); lineTo(7f, 21f); lineTo(17f, 21f)
                lineTo(17f, 19f); lineTo(13f, 19f); lineTo(13f, 15.9f)
                curveTo(14.63f, 15.57f, 15.98f, 14.44f, 16.61f, 12.94f)
                curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f); lineTo(21f, 7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f); close()
                moveTo(5f, 8f); lineTo(5f, 7f); lineTo(7f, 7f); lineTo(7f, 10.82f)
                curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f); close()
                moveTo(19f, 8f); curveTo(19f, 9.3f, 18.16f, 10.4f, 17f, 10.82f)
                lineTo(17f, 7f); lineTo(19f, 7f); lineTo(19f, 8f); close()
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        vector("Sparkle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); lineTo(14.5f, 9.5f); lineTo(22f, 12f)
                lineTo(14.5f, 14.5f); lineTo(12f, 22f); lineTo(9.5f, 14.5f)
                lineTo(2f, 12f); lineTo(9.5f, 9.5f); close()
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        vector("Shuffle") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10.59f, 9.17f); lineTo(5.41f, 4f); lineTo(4f, 5.41f)
                lineTo(9.17f, 10.58f); close()
                moveTo(14.5f, 4f); lineTo(16.54f, 6.04f); lineTo(4f, 18.59f)
                lineTo(5.41f, 20f); lineTo(17.96f, 7.46f); lineTo(20f, 9.5f)
                lineTo(20f, 4f); close()
                moveTo(14.83f, 13.41f); lineTo(13.42f, 14.82f); lineTo(16.55f, 17.95f)
                lineTo(14.5f, 20f); lineTo(20f, 20f); lineTo(20f, 14.5f)
                lineTo(17.96f, 16.54f); close()
            }
        }
    }

    val Translate: ImageVector by lazy {
        vector("Translate") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.87f, 15.07f); lineTo(10.33f, 12.56f); lineTo(10.36f, 12.53f)
                curveTo(12.1f, 10.59f, 13.34f, 8.36f, 14.07f, 6f)
                lineTo(17f, 6f); lineTo(17f, 4f); lineTo(10f, 4f); lineTo(10f, 2f)
                lineTo(8f, 2f); lineTo(8f, 4f); lineTo(1f, 4f); lineTo(1f, 6f)
                lineTo(12.17f, 6f); curveTo(11.5f, 7.92f, 10.44f, 9.75f, 9f, 11.35f)
                curveTo(8.07f, 10.32f, 7.3f, 9.19f, 6.69f, 8f)
                lineTo(4.69f, 8f); curveTo(5.42f, 9.63f, 6.42f, 11.17f, 7.67f, 12.56f)
                lineTo(2.58f, 17.58f); lineTo(4f, 19f); lineTo(9f, 14f)
                lineTo(12.11f, 17.11f); close()
                moveTo(18.5f, 10f); lineTo(16.5f, 10f); lineTo(12f, 22f); lineTo(14f, 22f)
                lineTo(15.12f, 19f); lineTo(19.87f, 19f); lineTo(21f, 22f); lineTo(23f, 22f); close()
                moveTo(15.88f, 17f); lineTo(17.5f, 12.67f); lineTo(19.12f, 17f); close()
            }
        }
    }

    val VolumeUp: ImageVector by lazy {
        vector("VolumeUp") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 9f); lineTo(3f, 15f); lineTo(7f, 15f); lineTo(12f, 20f)
                lineTo(12f, 4f); lineTo(7f, 9f); close()
                moveTo(16.5f, 12f); curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f)
                lineTo(14f, 16.02f); curveTo(15.48f, 15.29f, 16.5f, 13.77f, 16.5f, 12f); close()
                moveTo(14f, 3.23f); lineTo(14f, 5.29f)
                curveTo(16.89f, 6.15f, 19f, 8.83f, 19f, 12f)
                curveTo(19f, 15.17f, 16.89f, 17.85f, 14f, 18.71f)
                lineTo(14f, 20.77f); curveTo(18.01f, 19.86f, 21f, 16.28f, 21f, 12f)
                curveTo(21f, 7.72f, 18.01f, 4.14f, 14f, 3.23f); close()
            }
        }
    }

    val Replay: ImageVector by lazy {
        vector("Replay") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 5f); lineTo(12f, 1f); lineTo(7f, 6f); lineTo(12f, 11f); lineTo(12f, 7f)
                curveTo(15.31f, 7f, 18f, 9.69f, 18f, 13f)
                curveTo(18f, 16.31f, 15.31f, 19f, 12f, 19f)
                curveTo(8.69f, 19f, 6f, 16.31f, 6f, 13f)
                lineTo(4f, 13f); curveTo(4f, 17.42f, 7.58f, 21f, 12f, 21f)
                curveTo(16.42f, 21f, 20f, 17.42f, 20f, 13f)
                curveTo(20f, 8.58f, 16.42f, 5f, 12f, 5f); close()
            }
        }
    }

    val CheckBox: ImageVector by lazy {
        vector("CheckBox") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 3f); lineTo(5f, 3f); curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
                lineTo(3f, 19f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
                lineTo(19f, 21f); curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f)
                lineTo(21f, 5f); curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f); close()
                moveTo(10f, 17f); lineTo(5f, 12f); lineTo(6.41f, 10.59f)
                lineTo(10f, 14.17f); lineTo(17.59f, 6.58f); lineTo(19f, 8f); close()
            }
        }
    }

    val CalendarToday: ImageVector by lazy {
        vector("CalendarToday") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 3f); lineTo(19f, 3f); lineTo(19f, 1f); lineTo(17f, 1f); lineTo(17f, 3f)
                lineTo(7f, 3f); lineTo(7f, 1f); lineTo(5f, 1f); lineTo(5f, 3f); lineTo(4f, 3f)
                curveTo(2.9f, 3f, 2f, 3.9f, 2f, 5f); lineTo(2f, 21f)
                curveTo(2f, 22.1f, 2.9f, 23f, 4f, 23f); lineTo(20f, 23f)
                curveTo(21.1f, 23f, 22f, 22.1f, 22f, 21f); lineTo(22f, 5f)
                curveTo(22f, 3.9f, 21.1f, 3f, 20f, 3f); close()
                moveTo(20f, 21f); lineTo(4f, 21f); lineTo(4f, 8f); lineTo(20f, 8f); close()
            }
        }
    }

    val Folder: ImageVector by lazy {
        vector("Folder") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 4f); lineTo(4f, 4f); curveTo(2.9f, 4f, 2.01f, 4.9f, 2.01f, 6f)
                lineTo(2f, 18f); curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
                lineTo(20f, 20f); curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
                lineTo(22f, 8f); curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
                lineTo(12f, 6f); lineTo(10f, 4f); close()
            }
        }
    }

    val Notifications: ImageVector by lazy {
        vector("Notifications") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 22f); curveTo(13.1f, 22f, 14f, 21.1f, 14f, 20f)
                lineTo(10f, 20f); curveTo(10f, 21.1f, 10.89f, 22f, 12f, 22f); close()
                moveTo(18f, 16f); lineTo(18f, 11f)
                curveTo(18f, 7.93f, 16.36f, 5.36f, 13.5f, 4.68f); lineTo(13.5f, 4f)
                curveTo(13.5f, 3.17f, 12.83f, 2.5f, 12f, 2.5f)
                curveTo(11.17f, 2.5f, 10.5f, 3.17f, 10.5f, 4f); lineTo(10.5f, 4.68f)
                curveTo(7.63f, 5.36f, 6f, 7.92f, 6f, 11f); lineTo(6f, 16f)
                lineTo(4f, 18f); lineTo(4f, 19f); lineTo(20f, 19f); lineTo(20f, 18f); close()
            }
        }
    }

    val Upload: ImageVector by lazy {
        vector("Upload") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 20f); lineTo(19f, 20f); lineTo(19f, 18f); lineTo(5f, 18f); close()
                moveTo(5f, 10f); lineTo(9f, 10f); lineTo(9f, 16f); lineTo(15f, 16f)
                lineTo(15f, 10f); lineTo(19f, 10f); lineTo(12f, 3f); close()
            }
        }
    }

    val Download: ImageVector by lazy {
        vector("Download") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 20f); lineTo(19f, 20f); lineTo(19f, 18f); lineTo(5f, 18f); close()
                moveTo(19f, 9f); lineTo(15f, 9f); lineTo(15f, 3f); lineTo(9f, 3f)
                lineTo(9f, 9f); lineTo(5f, 9f); lineTo(12f, 16f); close()
            }
        }
    }

    val Delete: ImageVector by lazy {
        vector("Delete") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f); curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
                lineTo(16f, 21f); curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
                lineTo(18f, 7f); lineTo(6f, 7f); close()
                moveTo(19f, 4f); lineTo(15.5f, 4f); lineTo(14.5f, 3f)
                lineTo(9.5f, 3f); lineTo(8.5f, 4f); lineTo(5f, 4f)
                lineTo(5f, 6f); lineTo(19f, 6f); close()
            }
        }
    }

    val Target: ImageVector by lazy {
        vector("Target") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f); close()
                moveTo(12f, 20f); curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
                curveTo(4f, 7.59f, 7.59f, 4f, 12f, 4f)
                curveTo(16.41f, 4f, 20f, 7.59f, 20f, 12f)
                curveTo(20f, 16.41f, 16.41f, 20f, 12f, 20f); close()
                moveTo(12f, 7f); curveTo(9.24f, 7f, 7f, 9.24f, 7f, 12f)
                curveTo(7f, 14.76f, 9.24f, 17f, 12f, 17f)
                curveTo(14.76f, 17f, 17f, 14.76f, 17f, 12f)
                curveTo(17f, 9.24f, 14.76f, 7f, 12f, 7f); close()
                moveTo(12f, 14f); curveTo(10.9f, 14f, 10f, 13.1f, 10f, 12f)
                curveTo(10f, 10.9f, 10.9f, 10f, 12f, 10f)
                curveTo(13.1f, 10f, 14f, 10.9f, 14f, 12f)
                curveTo(14f, 13.1f, 13.1f, 14f, 12f, 14f); close()
            }
        }
    }

    private inline fun vector(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()
}
