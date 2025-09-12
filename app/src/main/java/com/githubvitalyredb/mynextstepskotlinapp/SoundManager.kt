package com.githubvitalyredb.mynextstepskotlinapp

import android.content.Context
import android.media.MediaPlayer

class SoundManager(context: Context) {
    private val clickSoundPlayer: MediaPlayer = MediaPlayer.create(context, R.raw.click_sound)
    private val historySoundPlayer: MediaPlayer = MediaPlayer.create(context, R.raw.history_sound)

    fun playClickSound() {
        if (clickSoundPlayer.isPlaying) {
            clickSoundPlayer.seekTo(0)
        } else {
            clickSoundPlayer.start()
        }
    }

    fun playHistorySound() {
        if (historySoundPlayer.isPlaying) {
            historySoundPlayer.seekTo(0)
        } else {
            historySoundPlayer.start()
        }
    }

    fun release() {
        clickSoundPlayer.release()
        historySoundPlayer.release()
    }
}