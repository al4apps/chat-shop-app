package com.al4apps.chatshop.core.design.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Иконки дизайн-системы. Собственные вектора (24x24, Material-стиль),
 * пополняются по мере разработки фич.
 */
object AppIcons {

    val Stop: ImageVector by lazy {
        ImageVector.Builder(
            name = "Stop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 6f)
                horizontalLineToRelative(12f)
                verticalLineToRelative(12f)
                horizontalLineTo(6f)
                close()
            }
        }.build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder(
            name = "Close",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 6.41f)
                lineTo(17.59f, 5f)
                lineTo(12f, 10.59f)
                lineTo(6.41f, 5f)
                lineTo(5f, 6.41f)
                lineTo(10.59f, 12f)
                lineTo(5f, 17.59f)
                lineTo(6.41f, 19f)
                lineTo(12f, 13.41f)
                lineTo(17.59f, 19f)
                lineTo(19f, 17.59f)
                lineTo(13.41f, 12f)
                close()
            }
        }.build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder(
            name = "Play",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 5f)
                verticalLineToRelative(14f)
                lineToRelative(11f, -7f)
                close()
            }
        }.build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f)
                horizontalLineToRelative(4f)
                verticalLineTo(5f)
                horizontalLineTo(6f)
                close()
                moveTo(14f, 5f)
                verticalLineToRelative(14f)
                horizontalLineToRelative(4f)
                verticalLineTo(5f)
                close()
            }
        }.build()
    }

    val Attach: ImageVector by lazy {
        ImageVector.Builder(
            name = "Attach",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(16.5f, 6f)
                verticalLineToRelative(11.5f)
                curveToRelative(0f, 2.21f, -1.79f, 4f, -4f, 4f)
                reflectiveCurveToRelative(-4f, -1.79f, -4f, -4f)
                verticalLineTo(5f)
                curveToRelative(0f, -1.38f, 1.12f, -2.5f, 2.5f, -2.5f)
                reflectiveCurveTo(13.5f, 3.62f, 13.5f, 5f)
                verticalLineToRelative(10.5f)
                curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
                reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
                verticalLineTo(6f)
                horizontalLineTo(10f)
                verticalLineToRelative(9.5f)
                curveToRelative(0f, 1.38f, 1.12f, 2.5f, 2.5f, 2.5f)
                reflectiveCurveToRelative(2.5f, -1.12f, 2.5f, -2.5f)
                verticalLineTo(5f)
                curveToRelative(0f, -2.21f, -1.79f, -4f, -4f, -4f)
                reflectiveCurveTo(7f, 2.79f, 7f, 5f)
                verticalLineToRelative(12.5f)
                curveToRelative(0f, 3.04f, 2.46f, 5.5f, 5.5f, 5.5f)
                reflectiveCurveToRelative(5.5f, -2.46f, 5.5f, -5.5f)
                verticalLineTo(6f)
                horizontalLineToRelative(-1.5f)
                close()
            }
        }.build()
    }

    val Send: ImageVector by lazy {
        ImageVector.Builder(
            name = "Send",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(2.01f, 21f)
                lineTo(23f, 12f)
                lineTo(2.01f, 3f)
                lineTo(2f, 10f)
                lineToRelative(15f, 2f)
                lineToRelative(-15f, 2f)
                close()
            }
        }.build()
    }

    val Plus: ImageVector by lazy {
        ImageVector.Builder(
            name = "Plus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 13f)
                horizontalLineToRelative(-6f)
                verticalLineToRelative(6f)
                horizontalLineToRelative(-2f)
                verticalLineToRelative(-6f)
                horizontalLineTo(5f)
                verticalLineToRelative(-2f)
                horizontalLineToRelative(6f)
                verticalLineTo(5f)
                horizontalLineToRelative(2f)
                verticalLineToRelative(6f)
                horizontalLineToRelative(6f)
                verticalLineToRelative(2f)
                close()
            }
        }.build()
    }

    val Chat: ImageVector by lazy {
        ImageVector.Builder(
            name = "Chat",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 2f)
                horizontalLineTo(4f)
                curveTo(2.9f, 2f, 2f, 2.9f, 2f, 4f)
                verticalLineToRelative(18f)
                lineToRelative(4f, -4f)
                horizontalLineToRelative(14f)
                curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                verticalLineTo(4f)
                curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
                close()
            }
        }.build()
    }

    val Mic: ImageVector by lazy {
        ImageVector.Builder(
            name = "Mic",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 14f)
                curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
                verticalLineTo(5f)
                curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
                reflectiveCurveTo(9f, 3.34f, 9f, 5f)
                verticalLineToRelative(6f)
                curveTo(9f, 12.66f, 10.34f, 14f, 12f, 14f)
                close()
                moveTo(17f, 11f)
                curveToRelative(0f, 2.76f, -2.24f, 5f, -5f, 5f)
                reflectiveCurveToRelative(-5f, -2.24f, -5f, -5f)
                horizontalLineTo(5f)
                curveToRelative(0f, 3.53f, 2.61f, 6.43f, 6f, 6.92f)
                verticalLineTo(21f)
                horizontalLineToRelative(2f)
                verticalLineToRelative(-3.08f)
                curveToRelative(3.39f, -0.49f, 6f, -3.39f, 6f, -6.92f)
                horizontalLineTo(17f)
                close()
            }
        }.build()
    }

    val CheckCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "CheckCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
                reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                close()
                moveTo(10f, 17f)
                lineToRelative(-5f, -5f)
                lineToRelative(1.41f, -1.41f)
                lineTo(10f, 14.17f)
                lineToRelative(7.59f, -7.59f)
                lineTo(19f, 8f)
                lineToRelative(-9f, 9f)
                close()
            }
        }.build()
    }

    val ArrowBack: ImageVector by lazy {
        ImageVector.Builder(
            name = "ArrowBack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
            autoMirror = true,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 11f)
                horizontalLineTo(7.83f)
                lineToRelative(5.59f, -5.59f)
                lineTo(12f, 4f)
                lineToRelative(-8f, 8f)
                lineToRelative(8f, 8f)
                lineToRelative(1.41f, -1.41f)
                lineTo(7.83f, 13f)
                horizontalLineTo(20f)
                verticalLineTo(11f)
                close()
            }
        }.build()
    }

    val Receipt: ImageVector by lazy {
        ImageVector.Builder(
            name = "Receipt",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 3f)
                horizontalLineTo(5f)
                curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
                verticalLineToRelative(16f)
                lineToRelative(3f, -2f)
                lineToRelative(3f, 2f)
                lineToRelative(3f, -2f)
                lineToRelative(3f, 2f)
                lineToRelative(3f, -2f)
                lineToRelative(3f, 2f)
                verticalLineTo(5f)
                curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
                close()
                moveTo(17f, 15f)
                horizontalLineTo(7f)
                verticalLineToRelative(-2f)
                horizontalLineToRelative(10f)
                verticalLineTo(15f)
                close()
                moveTo(17f, 11f)
                horizontalLineTo(7f)
                verticalLineTo(9f)
                horizontalLineToRelative(10f)
                verticalLineTo(11f)
                close()
                moveTo(17f, 7f)
                horizontalLineTo(7f)
                verticalLineTo(5f)
                horizontalLineToRelative(10f)
                verticalLineTo(7f)
                close()
            }
        }.build()
    }

    val Payment: ImageVector by lazy {
        ImageVector.Builder(
            name = "Payment",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 4f)
                horizontalLineTo(4f)
                curveTo(2.89f, 4f, 2.01f, 4.89f, 2.01f, 6f)
                lineTo(2f, 18f)
                curveTo(2f, 19.11f, 2.89f, 20f, 4f, 20f)
                horizontalLineToRelative(16f)
                curveToRelative(1.11f, 0f, 2f, -0.89f, 2f, -2f)
                verticalLineTo(6f)
                curveTo(22f, 4.89f, 21.11f, 4f, 20f, 4f)
                close()
                moveTo(20f, 18f)
                horizontalLineTo(4f)
                verticalLineTo(12f)
                horizontalLineToRelative(16f)
                verticalLineTo(18f)
                close()
                moveTo(20f, 8f)
                horizontalLineTo(4f)
                verticalLineTo(6f)
                horizontalLineToRelative(16f)
                verticalLineTo(8f)
                close()
            }
        }.build()
    }

    val Package: ImageVector by lazy {
        ImageVector.Builder(
            name = "Package",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 2f)
                horizontalLineTo(4f)
                curveTo(3f, 2f, 2f, 2.9f, 2f, 4f)
                verticalLineToRelative(3.01f)
                curveToRelative(0f, 0.72f, 0.43f, 1.34f, 1f, 1.69f)
                verticalLineTo(20f)
                curveToRelative(0f, 1.1f, 1.1f, 2f, 2f, 2f)
                horizontalLineToRelative(14f)
                curveToRelative(0.9f, 0f, 2f, -0.9f, 2f, -2f)
                verticalLineTo(8.7f)
                curveToRelative(0.57f, -0.35f, 1f, -0.97f, 1f, -1.69f)
                verticalLineTo(4f)
                curveTo(22f, 2.9f, 21f, 2f, 20f, 2f)
                close()
                moveTo(15f, 14f)
                horizontalLineTo(9f)
                verticalLineToRelative(-2f)
                horizontalLineToRelative(6f)
                verticalLineTo(14f)
                close()
                moveTo(20f, 7f)
                horizontalLineTo(4f)
                verticalLineTo(4f)
                horizontalLineToRelative(16f)
                verticalLineTo(7f)
                close()
            }
        }.build()
    }

    val Cancel: ImageVector by lazy {
        ImageVector.Builder(
            name = "Cancel",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
                reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
                reflectiveCurveTo(17.52f, 2f, 12f, 2f)
                close()
                moveTo(17f, 15.59f)
                lineTo(15.59f, 17f)
                lineTo(12f, 13.41f)
                lineTo(8.41f, 17f)
                lineTo(7f, 15.59f)
                lineTo(10.59f, 12f)
                lineTo(7f, 8.41f)
                lineTo(8.41f, 7f)
                lineTo(12f, 10.59f)
                lineTo(15.59f, 7f)
                lineTo(17f, 8.41f)
                lineTo(13.41f, 12f)
                close()
            }
        }.build()
    }

    val Lock: ImageVector by lazy {
        ImageVector.Builder(
            name = "Lock",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 8f)
                horizontalLineToRelative(-1f)
                verticalLineTo(6f)
                curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f)
                reflectiveCurveTo(7f, 3.24f, 7f, 6f)
                verticalLineToRelative(2f)
                horizontalLineTo(6f)
                curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                verticalLineToRelative(10f)
                curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                horizontalLineToRelative(12f)
                curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                verticalLineTo(10f)
                curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                close()
                moveTo(12f, 17f)
                curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
                reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
                reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
                reflectiveCurveTo(13.1f, 17f, 12f, 17f)
                close()
                moveTo(15.1f, 8f)
                horizontalLineTo(8.9f)
                verticalLineTo(6f)
                curveToRelative(0f, -1.71f, 1.39f, -3.1f, 3.1f, -3.1f)
                curveToRelative(1.71f, 0f, 3.1f, 1.39f, 3.1f, 3.1f)
                verticalLineTo(8f)
                close()
            }
        }.build()
    }

    val More: ImageVector by lazy {
        icon("More") {
            path(fill = SolidColor(Color.Black)) {
                circle(5f, 12f, 2f)
                circle(12f, 12f, 2f)
                circle(19f, 12f, 2f)
            }
        }
    }

    val MoreVert: ImageVector by lazy {
        icon("MoreVert") {
            path(fill = SolidColor(Color.Black)) {
                circle(12f, 5f, 2f)
                circle(12f, 12f, 2f)
                circle(12f, 19f, 2f)
            }
        }
    }

    val Tune: ImageVector by lazy {
        icon("Tune") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(3f, 7f); horizontalLineTo(21f)
                moveTo(3f, 12f); horizontalLineTo(21f)
                moveTo(3f, 17f); horizontalLineTo(21f)
            }
            path(fill = SolidColor(Color.Black)) {
                circle(9f, 7f, 2.6f)
                circle(15f, 12f, 2.6f)
                circle(7f, 17f, 2.6f)
            }
        }
    }

    val Search: ImageVector by lazy {
        icon("Search") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                circleStroke(10.5f, 10.5f, 6.4f)
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(15.4f, 15.4f); lineTo(20f, 20f)
            }
        }
    }

    val Person: ImageVector by lazy {
        icon("Person") {
            path(fill = SolidColor(Color.Black)) {
                circle(12f, 8f, 3.8f)
                moveTo(4.8f, 19.8f)
                curveTo(4.8f, 15.9f, 8f, 14.2f, 12f, 14.2f)
                curveTo(16f, 14.2f, 19.2f, 15.9f, 19.2f, 19.8f)
                close()
            }
        }
    }

    val Block: ImageVector by lazy {
        icon("Block") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                circleStroke(12f, 12f, 9f)
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(5.8f, 5.8f); lineTo(18.2f, 18.2f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("ChevronRight") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.6f, 5.8f); lineTo(8.2f, 7.2f); lineTo(12.8f, 12f)
                lineTo(8.2f, 16.8f); lineTo(9.6f, 18.2f); lineTo(15.6f, 12f)
                close()
            }
        }
    }

    val Logout: ImageVector by lazy {
        icon("Logout") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 4f); lineTo(11f, 4f); lineTo(11f, 6f); lineTo(6f, 6f)
                lineTo(6f, 18f); lineTo(11f, 18f); lineTo(11f, 20f); lineTo(4f, 20f)
                close()
                moveTo(13.5f, 11f); lineTo(17.6f, 11f); lineTo(15.4f, 8.8f)
                lineTo(16.8f, 7.4f); lineTo(21f, 11.6f); lineTo(16.8f, 15.8f)
                lineTo(15.4f, 14.4f); lineTo(17.6f, 12.2f); lineTo(13.5f, 12.2f)
                close()
            }
        }
    }

    val Shield: ImageVector by lazy {
        icon("Shield") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); lineTo(20f, 5.5f); lineTo(20f, 11f)
                curveTo(20f, 16f, 16.6f, 20.4f, 12f, 22f)
                curveTo(7.4f, 20.4f, 4f, 16f, 4f, 11f)
                lineTo(4f, 5.5f)
                close()
            }
        }
    }

    val Download: ImageVector by lazy {
        icon("Download") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11f, 3f); lineTo(13f, 3f); lineTo(13f, 12.2f)
                lineTo(16.6f, 8.6f); lineTo(18f, 10f); lineTo(12f, 16f)
                lineTo(6f, 10f); lineTo(7.4f, 8.6f); lineTo(11f, 12.2f)
                close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 20f); horizontalLineTo(20f)
            }
        }
    }

    val Schedule: ImageVector by lazy {
        icon("Schedule") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                circleStroke(12f, 12f, 9f)
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 7f); lineTo(12f, 12f); lineTo(16f, 14f)
            }
        }
    }

    val Undo: ImageVector by lazy {
        icon("Undo") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(5f, 9f); lineTo(13f, 9f)
                curveTo(16.9f, 9f, 20f, 12.1f, 20f, 16f)
                curveTo(20f, 18f, 19.2f, 19.8f, 18f, 21f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 5f); lineTo(4f, 9f); lineTo(8f, 13f); lineTo(8f, 10f)
                lineTo(4f, 10f); lineTo(4f, 8f); lineTo(8f, 8f)
                close()
            }
        }
    }

    val Edit: ImageVector by lazy {
        icon("Edit") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 17.2f); lineTo(3f, 21f); lineTo(6.8f, 21f)
                lineTo(17.8f, 10f); lineTo(14f, 6.2f)
                close()
                moveTo(19.7f, 8.1f)
                curveTo(20.1f, 7.7f, 20.1f, 7.1f, 19.7f, 6.7f)
                lineTo(17.3f, 4.3f)
                curveTo(16.9f, 3.9f, 16.3f, 3.9f, 15.9f, 4.3f)
                lineTo(14.1f, 6.1f); lineTo(17.9f, 9.9f)
                close()
            }
        }
    }

    val Autorenew: ImageVector by lazy {
        icon("Autorenew") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(5.2f, 12f)
                curveTo(5.2f, 8.2f, 8.2f, 5.2f, 12f, 5.2f)
                curveTo(13.8f, 5.2f, 15.4f, 5.9f, 16.6f, 7.1f)
                moveTo(18.8f, 12f)
                curveTo(18.8f, 15.8f, 15.8f, 18.8f, 12f, 18.8f)
                curveTo(10.2f, 18.8f, 8.6f, 18.1f, 7.4f, 16.9f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.2f, 2.6f); lineTo(15.2f, 5f); lineTo(11.2f, 7.4f)
                close()
                moveTo(12.8f, 21.4f); lineTo(8.8f, 19f); lineTo(12.8f, 16.6f)
                close()
            }
        }
    }

    val Inbox: ImageVector by lazy {
        icon("Inbox") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.5f, 5f); lineTo(20.5f, 5f); lineTo(20.5f, 19f); lineTo(3.5f, 19f)
                close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(3.5f, 12.5f); lineTo(8.5f, 12.5f)
                lineTo(10f, 15f); lineTo(14f, 15f); lineTo(15.5f, 12.5f)
                lineTo(20.5f, 12.5f)
            }
        }
    }

    val Forum: ImageVector by lazy {
        icon("Forum") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.5f, 5f); lineTo(15.5f, 5f); lineTo(15.5f, 14f); lineTo(8f, 14f)
                lineTo(5f, 17f); lineTo(5f, 14f); lineTo(3.5f, 14f)
                close()
            }
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17.5f, 8f); lineTo(20.5f, 8f); lineTo(20.5f, 19f); lineTo(19f, 19f)
                lineTo(19f, 21.5f); lineTo(16f, 19f); lineTo(11f, 19f); lineTo(11f, 17f)
            }
        }
    }

    val AccountCircle: ImageVector by lazy {
        icon("AccountCircle") {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 2f) {
                circleStroke(12f, 12f, 9f)
            }
            path(fill = SolidColor(Color.Black)) {
                circle(12f, 9.5f, 3.2f)
                moveTo(6.6f, 18.2f)
                curveTo(7.4f, 15.6f, 9.4f, 14.4f, 12f, 14.4f)
                curveTo(14.6f, 14.4f, 16.6f, 15.6f, 17.4f, 18.2f)
                close()
            }
        }
    }

    val ArrowUpward: ImageVector by lazy {
        icon("ArrowUpward") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11f, 20f); lineTo(13f, 20f); lineTo(13f, 8.4f)
                lineTo(17f, 12.4f); lineTo(18.4f, 11f); lineTo(12f, 4.6f)
                lineTo(5.6f, 11f); lineTo(7f, 12.4f); lineTo(11f, 8.4f)
                close()
            }
        }
    }
}

private inline fun icon(name: String, crossinline block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

private fun androidx.compose.ui.graphics.vector.PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 2 * r, dy1 = 0f)
    arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -2 * r, dy1 = 0f)
    close()
}

private fun androidx.compose.ui.graphics.vector.PathBuilder.circleStroke(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 2 * r, dy1 = 0f)
    arcToRelative(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = -2 * r, dy1 = 0f)
}
