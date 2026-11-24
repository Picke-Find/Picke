package com.picke.presentation.util

private const val DUMMY_PERSPECTIVE_CONTENT_COUNT = 20

object DummyData {

    val dummyPerspectiveContents = List(DUMMY_PERSPECTIVE_CONTENT_COUNT) { index -> "더미 댓글 ${index + 1}" }
}