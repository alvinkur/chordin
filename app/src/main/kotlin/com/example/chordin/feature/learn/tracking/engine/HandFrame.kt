package com.example.chordin.feature.learn.tracking.engine

import com.example.chordin.data.model.Finger

/** Satu deteksi tangan: 21 landmark MediaPipe di koordinat overlay. Tidak memuat data frame kamera. */
data class HandFrame(val landmarks: List<Point2>) {

    init {
        require(landmarks.size == LANDMARK_COUNT) { "HandFrame needs $LANDMARK_COUNT landmarks, got ${landmarks.size}" }
    }

    fun tip(f: Finger): Point2 = landmarks[f.tipLandmark]

    companion object {
        const val LANDMARK_COUNT: Int = 21
    }
}
