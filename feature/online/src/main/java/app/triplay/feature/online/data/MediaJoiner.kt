package app.triplay.feature.online.data

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Build
import androidx.annotation.RequiresApi
import java.io.FileDescriptor
import java.nio.ByteBuffer

private const val DEFAULT_SAMPLE_BYTES = 4 * 1024 * 1024

/** Copies an H.264 picture and an AAC sound track into one MP4 file, without re-encoding. */
@RequiresApi(Build.VERSION_CODES.O)
internal fun joinMp4(video: FileDescriptor, audio: FileDescriptor, output: FileDescriptor) {
    val videoSource = MediaExtractor()
    val audioSource = MediaExtractor()
    val muxer = MediaMuxer(
        output,
        MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4,
    )
    try {
        videoSource.setDataSource(video)
        audioSource.setDataSource(audio)
        val videoFormat = videoSource.selectFirst("video/")
        val audioFormat = audioSource.selectFirst("audio/")
        val videoTrack = muxer.addTrack(videoFormat)
        val audioTrack = muxer.addTrack(audioFormat)
        muxer.start()
        videoSource.copyInto(
            muxer = muxer,
            track = videoTrack,
            format = videoFormat,
        )
        audioSource.copyInto(
            muxer = muxer,
            track = audioTrack,
            format = audioFormat,
        )
        muxer.stop()
    } finally {
        muxer.release()
        videoSource.release()
        audioSource.release()
    }
}

private fun MediaExtractor.selectFirst(mimePrefix: String): MediaFormat {
    for (index in 0 until trackCount) {
        val format = getTrackFormat(index)
        if (format.getString(MediaFormat.KEY_MIME)?.startsWith(mimePrefix) == true) {
            selectTrack(index)
            return format
        }
    }
    error("No $mimePrefix track")
}

private fun MediaExtractor.copyInto(muxer: MediaMuxer, track: Int, format: MediaFormat) {
    val size = if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
        format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE)
    } else {
        DEFAULT_SAMPLE_BYTES
    }
    val buffer = ByteBuffer.allocate(size)
    val info = MediaCodec.BufferInfo()
    while (true) {
        val read = readSampleData(
            buffer,
            0,
        )
        if (read < 0) break
        val isKeyFrame = sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC != 0
        info.set(
            0,
            read,
            sampleTime,
            if (isKeyFrame) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0,
        )
        muxer.writeSampleData(
            track,
            buffer,
            info,
        )
        advance()
    }
}
