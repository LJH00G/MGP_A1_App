package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.ui.graphics.Color
import com.nyp.mgp_a1_app.ui.theme.ThemedColor


data class ProjectTag(
    val label: String,
    val themedColor: ThemedColor
) {

    data class TagData(
        val index: Int,
        val themedColor: ThemedColor
    ) {
        val flag: UByte = (1u shl index).toUByte()
    }

    companion object {

        const val TOTAL_TAGS = 8

        val red = TagData(
            0,
            ThemedColor(
                Color(0xFFFF5A5A),
                Color(0xFFA62A2A)
            )
        )
        val orange = TagData(
            1,
            ThemedColor(
                Color(0xFFFF9962),
                Color(0xFFA16227)
            )
        )
        val yellow = TagData(
            2,
            ThemedColor(
                Color(0xFFFFDF70),
                Color(0xFFAF9B25)
            )
        )
        val green = TagData(
            3,
            ThemedColor(
                Color(0xFFC5FF6E),
                Color(0xFF7BA923)
            )
        )
        val teal = TagData(
            4,
            ThemedColor(
                Color(0xFF68FFCF),
                Color(0xFF23AD77)
            )
        )
        val cyan = TagData(
            5,
            ThemedColor(
                Color(0xFF60B9FF),
                Color(0xFF2782AD)
            )
        )
        val blue = TagData(
            6,
            ThemedColor(
                Color(0xFF627CFF),
                Color(0xFF1F44A1)
            )
        )
        val magenta = TagData(
            7,
            ThemedColor(
                Color(0xFFFF78FF),
                Color(0xFFAB1DAB)
            )
        )

        fun getTagData(index: Int): TagData {
            return when (index) {
                1 -> orange
                2 -> yellow
                3 -> green
                4 -> teal
                5 -> cyan
                6 -> blue
                7 -> magenta
                else -> red
            }
        }

        fun getTag(index: Int, project: Project): ProjectTag {
            return ProjectTag(
                project.tagLabels[index],
                getTagData(index).themedColor
            )
        }
    }
}