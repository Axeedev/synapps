package com.example.synapps.presentation.other_icons
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.PathFillType
object CustomIcons {



    val Bookmark: ImageVector
        get() {
            if (_Bookmark != null) return _Bookmark!!

            _Bookmark = ImageVector.Builder(
                name = "Bookmark",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 960f,
                viewportHeight = 960f
            ).apply {
                path(
                    fill = SolidColor(Color(0xFF000000))
                ) {
                    moveTo(200f, 840f)
                    verticalLineToRelative(-640f)
                    quadToRelative(0f, -33f, 23.5f, -56.5f)
                    reflectiveQuadTo(280f, 120f)
                    horizontalLineToRelative(400f)
                    quadToRelative(33f, 0f, 56.5f, 23.5f)
                    reflectiveQuadTo(760f, 200f)
                    verticalLineToRelative(640f)
                    lineTo(480f, 720f)
                    close()
                    moveToRelative(80f, -122f)
                    lineToRelative(200f, -86f)
                    lineToRelative(200f, 86f)
                    verticalLineToRelative(-518f)
                    horizontalLineTo(280f)
                    close()
                    moveToRelative(0f, -518f)
                    horizontalLineToRelative(400f)
                    close()
                }
            }.build()

            return _Bookmark!!
        }

    private var _Bookmark: ImageVector? = null



    val BookmarkFilled: ImageVector
        get() {
            if (_BookmarkFilled != null) return _BookmarkFilled!!

            _BookmarkFilled = ImageVector.Builder(
                name = "BookmarkFilled",
                defaultWidth = 15.dp,
                defaultHeight = 15.dp,
                viewportWidth = 15f,
                viewportHeight = 15f
            ).apply {
                path(
                    fill = SolidColor(Color.Black),
                    pathFillType = PathFillType.EvenOdd
                ) {
                    moveTo(3.5f, 2f)
                    curveTo(3.22386f, 2f, 3f, 2.22386f, 3f, 2.5f)
                    verticalLineTo(13.5f)
                    curveTo(3f, 13.6818f, 3.09864f, 13.8492f, 3.25762f, 13.9373f)
                    curveTo(3.41659f, 14.0254f, 3.61087f, 14.0203f, 3.765f, 13.924f)
                    lineTo(7.5f, 11.5896f)
                    lineTo(11.235f, 13.924f)
                    curveTo(11.3891f, 14.0203f, 11.5834f, 14.0254f, 11.7424f, 13.9373f)
                    curveTo(11.9014f, 13.8492f, 12f, 13.6818f, 12f, 13.5f)
                    verticalLineTo(2.5f)
                    curveTo(12f, 2.22386f, 11.7761f, 2f, 11.5f, 2f)
                    horizontalLineTo(3.5f)
                    close()
                }
            }.build()

            return _BookmarkFilled!!
        }

    private var _BookmarkFilled: ImageVector? = null




}