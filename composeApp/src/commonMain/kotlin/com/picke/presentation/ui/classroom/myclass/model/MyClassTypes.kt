package com.picke.presentation.ui.classroom.myclass.model

import com.picke.resources.Res
import com.picke.resources.my_class_empty_all
import com.picke.resources.my_class_empty_ended
import com.picke.resources.my_class_empty_in_progress
import com.picke.resources.my_class_filter_all
import com.picke.resources.my_class_status_ended
import com.picke.resources.my_class_status_in_progress
import org.jetbrains.compose.resources.StringResource

enum class MyClassFilter(
    val labelRes: StringResource,
    val emptyMessageRes: StringResource
) {
    ALL(Res.string.my_class_filter_all, Res.string.my_class_empty_all),
    IN_PROGRESS(Res.string.my_class_status_in_progress, Res.string.my_class_empty_in_progress),
    ENDED(Res.string.my_class_status_ended, Res.string.my_class_empty_ended)
}